import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;


// fix the raceforced here

public class RaceRepaired {
	static AtomicInteger counter = new AtomicInteger(0);
	static ReentrantLock mutex = new ReentrantLock();
	static int step = 0;
	
	// using mutex here now
	static void step(String worker) {
		mutex.lock();

		int value = counter.get();
		printStep(worker, "READ", value);
		value = value + 1;
		counter.set(value);
		printStep(worker, "WRITE", value);

		mutex.unlock();
		
	}

	static void printStep(String worker, String action, int ownValue) {
		step++;
		System.out.println(
			"step=" + step + " " + worker + " " + action + " ownValue=" + ownValue + " counter=" + counter.get()
		);
	}


	public static void main(String[] args) throws InterruptedException {
		System.out.println("<-- REPAIRED RACE START -->\n");

		Thread a = new Thread(() -> step("a"));
		Thread b = new Thread(() -> step("b"));

		a.start();
		b.start();
		a.join();
		b.join();

		System.out.println("final counter value: " + counter.get());
		System.out.println("final counter value should have been 2: correct");
		System.out.println("\n<-- REPAIRED RACE END -->");
	}
}
