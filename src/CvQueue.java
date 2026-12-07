import java.util.concurrent.locks.Condition;

// Condition Variable mode

/* Note To self
 * Use the queue mutex with two condition variables, not_empty and not_full. A producer waits in a while loop
while occupancy == capacity. A consumer waits in a while loop while occupancy == 0. Each wait releases and later
reacquires the same queue mutex.
Change the queue state and notify the relevant condition while holding that mutex, then unlock. Recheck the
predicate after every wakeup. The consumer predicate is occupancy > 0; the producer predicate is occupancy <
capacity. Explain how this monitor-style design preserves occupancy bounds and FIFO order.
 *
 * */
public class CvQueue extends JobQueue {
	// what is the condition of the queue currently

	// producers wait when queue is full
	private final Condition notFull = lock.newCondition();
	
	//consumers wait when queue is empty
	private final Condition notEmpty = lock.newCondition();


	CvQueue(int capacity) {
		super(capacity);
	}
	
	// producers
	@Override
	void put(String item, String actor) throws InterruptedException {
		lock.lock();

		try {
			while (queue.size() == capacity) {
				notFull.await();
			}
			addAndLog(item, actor);
			notEmpty.signal();
		} finally {
			lock.unlock();
		}
	};

	// consumers
	@Override
	String get(String actor) throws InterruptedException {
		lock.lock();
		try {
			while (queue.isEmpty()) {
				notEmpty.await();
			}
			String item = removeAndLog(actor);
			notFull.signal();
			return item;
		} finally {
			lock.unlock();
		}
	};

}
