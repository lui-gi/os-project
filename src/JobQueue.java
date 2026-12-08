import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import java.nio.file.Path;
/* note to self, for ez access
 You may use standard threads, mutexes, condition variables, semaphores, atomics, and ordinary containers.
Implement queue synchronization yourself behind put/get operations or equivalent protected methods. Do not
use a built-in blocking queue, executor, thread pool, synchronized collection, custom spinlock, custom
semaphore internals, or one global lock around the entire workload.
Use one queue mutex to protect queue state, occupancy, event-log bookkeeping, and shared statistics updates.
Keep locked work short. Job processing and artificial delays must occur outside the queue mutex. All accesses to
the shared queue must follow its protection rule.
*/

// this is for fifo queue, lock + printing stats n stuff
public abstract class JobQueue {
	// max amt of stuff in the queue
	final int capacity;
	// my queue, which is fifo, holds job IDs or STOP
	final ArrayDeque<String> queue = new ArrayDeque<>();
	// mutex locky for the queue
	final ReentrantLock lock = new ReentrantLock();

	private final List<String> events = new ArrayList<>();
	int produced;
	int dequeued;
	int completed;
	long resultSum;
	int maxOccupancy;

	public JobQueue(int capacity) {
		this.capacity = capacity;
	}

	abstract void put(String item, String actor) throws InterruptedException;
	abstract String get(String actor) throws InterruptedException;

	static boolean isStop(String item) {
		return item.startsWith("STOP");
	}
	
	// will use this to change queue, update dem stats, and record whatever happened
	void addAndLog(String item, String actor) {
		queue.addLast(item);
		maxOccupancy = Math.max(maxOccupancy, queue.size());

		
		if (isStop(item)) {
			log(actor, "STOP_ENQ", item, "-");
		} else {
			produced++;
			log(actor, "ENQ", item, "-");
		}
	}

	// same thing ^
	String removeAndLog(String actor) {
		String item = queue.removeFirst();
		
		if (isStop(item)) {
			log(actor, "STOP_GET", item, "-");
		} else {
			dequeued++;
			log(actor, "DEQ", item, "-");
		}
		return item;
	}

	void done(String actor, int job, long result) {
		lock.lock();

		try {
			completed++;
			resultSum += result;
			log(actor, "DONE", String.valueOf(job), String.valueOf(result));
		} finally {
			lock.unlock();
		}

		
	}

	private void log (String actor, String event, String jobId, String result) {
		int seq = events.size() + 1;

		events.add(
			seq + "," + actor + "," + event + "," + jobId + "," + queue.size() + "," + result
		);
	}

	void writeCsv(Path file) throws IOException {
		List<String> lines = new ArrayList<>();

		lines.add("seq,actor,event,job_id,occupancy,result");
		lines.addAll(events);
		Files.write(file, lines);
	}


}
