public class SmokeTest {
	public static void main(String[] args) throws InterruptedException {
		// make two of these guys and print its ID once
		Thread worker1 = new Thread(() -> System.out.println("Harry"));
		Thread worker2 = new Thread(() -> System.out.println("Robbie"));
		
		worker1.start();
		worker2.start();
		worker1.join();
		worker2.join();

		System.out.println("smoke test test test");



		/* IGNORE TESTING
		Thread[] workers = new Thread[2];
		for (int i = 0; i < 2; i++) {
			int id = i;
			workers[i] = new Thread()
		}
		Thread luigi = Thread.currentThread();

		System.out.println("TESTINGINTEPOIHJT:DLOKHJAP be like" + luigi);
		*/
	}
}
