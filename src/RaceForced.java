// note to self: this is for the atomic counter
import java.util.concurrenct.atomic.AtomicInteger;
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

	// actual threads and lost update test here
	public static void main(String[] args) {
		System.out.println("<-- FORCED RACE START -->");
		System.out.println("counter initial value: " + counter.get());

		Thread a = new Thread();
		Thread b = new Thread();

		a.start();
		b.start();
		a.join();
		b.join();

		System.out.println(counter.get());
	}

}

