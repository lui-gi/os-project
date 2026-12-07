public class SmokeTest {
	public static void main(String[] args) {
		
		/*
		Thread[] workers = new Thread[2];
		for (int i = 0; i < 2; i++) {
			int id = i;
			workers[i] = new Thread()
		}
		*/
		Thread james = new Thread();
		james.setName("MF JAMES");

		james.start();
	}
}
