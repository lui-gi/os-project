// note to self: this is for the atomic counter
import java.util.concurrent.atomic.AtomicInteger;
// replaces sleep() function, etc. (used for waiting until certain amount of threads reach whatever line)
import java.util.concurrent.CyclicBarrier; 
// note to self: Mutex = ReentrantLock
import java.util.concurrent.locks.ReentrantLock;


// forcing lost update (make both read old val b4 writing)

// remember " Do not rely on sleep, CPU speed, repeated lucky runs, or an atomic increment operation.
public class RaceForced {
	static AtomicInteger counter = new AtomicInteger(0);
	static CyclicBarrier gate = new CyclicBarrier(2);
	static ReentrantLock printLock = new ReentrantLock();
	static int step = 0;
	
	static void step(String worker) {
		int value = counter.get();
		printStep(worker, "READ", value);
		value = value + 1;

		// gate.await(); error: "must be caught or declared to be thrown"
		try {
			gate.await();	
		} catch (Exception e) {
			System.err.println(e);
		}


		counter.set(value);
		printStep(worker, "WRITE", value);

	}
	static void printStep(String worker, String action, int ownValue) {
		step++;
		System.out.println(step + " " + worker + " " + action + " ownValue=" + ownValue + " counter=" + counter.get());

	}

	// actual threads and lost update test here
	public static void main(String[] args) throws InterruptedException {
		System.out.println("<-- FORCED RACE START -->\n");
		System.out.println("counter initial value: " + counter.get());
		System.out.println("step worker action ownValue counter");

		Thread a = new Thread(() -> step("a"));
		Thread b = new Thread(() -> step("b"));

		a.start();
		b.start();
		a.join();
		b.join();

		System.out.println("final counter value: " + counter.get());
		System.out.println("final counter value should have been 2");
		System.out.println("\n<-- FORCED RACE END -->");
	}

}

