import java.util.concurrent.Semaphore;
/*note to self
 * Use the same workload, FIFO behavior, event format, and summary fields. Initialize empty=capacity and full=0. A
producer acquires an empty permit before acquiring the queue mutex. A consumer acquires a full permit before
acquiring that mutex. Protect the actual queue and event log with the mutex. Release the mutex before
supplying the corresponding full or empty permit.
Permits represent availability, not resource identities. Counts may temporarily differ from physical occupancy
when a thread has reserved a permit. Do not require empty+full=capacity at every intermediate instruction.
Physical occupancy must always stay between 0 and capacity.*/

public class SemQueue extends JobQueue {
	private final Semaphore emptySlots;
	private final Semaphore fullSlots = new Semaphore(0);

	SemQueue(int capacity) {
		super(capacity);
		emptySlots = new Semaphore(capacity);
	}
	
	// take permit before lock + give permit back afteer uunlocking
	
	// reserve free space, then enter crit sec, then insert, then unlock and leave, lastly announce
	@Override
	void put(String item, String actor) throws InterruptedException {
		emptySlots.acquire();
		lock.lock();
		try {
			addAndLog(item, actor);
		} finally {
			lock.unlock();
		}
		fullSlots.release();
	}	
	// reserve itmem, remove head, unlock the n announce with one more free space
	@Override 
	String get(String actor) throws InterruptedException {
		fullSlots.acquire();
		String item;
		lock.lock();
		try {
			item = removeAndLog(actor);

		} finally {
			lock.unlock();
		}
		emptySlots.release();
		return item;
	}


}
