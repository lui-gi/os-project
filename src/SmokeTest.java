public class SmokeTest {
	public static void main(String[] args) throws InterruptedException {
		System.out.println("<-- SMOKE TEST BEGIN -->\n");

		// look up "Runnable" maybe
		// make two of these guys and print its ID once
		Thread worker1 = new Thread(() -> System.out.println("worker 1 running"));
		Thread worker2 = new Thread(() -> System.out.println("worker 2 running"));
		
		worker1.start();
		worker2.start();
		worker1.join();
		worker2.join();

		System.out.println("both workers (worker 1 & worker 2) joined. < smoke test donzo >");
		System.out.println("\n<-- SMOKE TEST DONE -->");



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
