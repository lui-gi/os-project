import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Checker {

}
// testing cv mode first, load config first though
public class Main 
{
	static Thread startConsumer(JobQueue queue, String name, Config config) {
		Thread thread = new Thread(() -> {
			try {
				while(true) {
					// snagging the jobs
					String item = queue.get(name);
					
					if (JobQueue.isStop(item)) {
						return;
					}
					// getting the int job value from the item string
					int job = Integer.parseInt(item);

					// now sleep? (idk any other way to do it without using sleep) if delay exists
					if (config.delayMs > 0) {
						Thread.sleep((long) units(job, config.seed) * config.delayMs);
					}
					
					queue.done(name, job, result(job, config.seed));
				}

			} catch (InterruptedException e) {
				exit(2, name + " was interrupted");
			}
		});

		thread.start();
		return thread;
	}

	static Thread startProducer(JobQueue queue, int p, Config config) {
		String name = "P" + p;

		Thread thread = new Thread(() -> {
			try {
				for (int job = p+1; job <= config.jobs; job += config.producers) {
					// for the producers
					queue.put(String.valueOf(job), name);
				}
			} catch (InterruptedException e) {
				exit(2, name + " was interrupted");
			}
		});

		thread.start();
		return thread;
	}
	
	static long payload(int job, int seed) {
		return (37L * job + 11L * seed) % 1000;
	}

	static int units(int job, int seed) {
		return 1 + (job + seed) % 5;
	}

	static long result(int job, int seed) {
		return payload(job, seed) * units(job, seed) + job;
	}

	static String argument(String[] args, String flag) {
		for (int i=0; i+1 < args.length; i++) {
			if (args[i].equals(flag)) {
				return args[i+1];
			}
		}

		// if it didn't already return then somethin is wrong,
		exit(1, "missing " + flag + "\nusage: java -cp out/src Main --mode cv|sem --config path/to/file --out directory");
		return null;
	}

	static void exit(int status, String message) {
		System.err.println("error: " + message);
		System.exit(status);
	}

	// MAIN TESTING HERE 
	public static void main(String[] args) throws IOException, InterruptedException 
	{
		String mode = argument(args, "--mode");
		String configFile = argument(args, "--config");
		String outDir = argument(args, "--out");

		if (!mode.equals("cv") && !mode.equals("sem")) {
			exit(1, "--mode MUST be either 'cv' or 'sem'");	
		}

		Config config = null;

		try {
			config = Config.load(configFile);
		} catch (IOException | IllegalArgumentException e) {
			exit(1, "The error file is: " + configFile + " and the error was " + e);
		}

		//JobQueue queue = mode.equals

		JobQueue queue = mode.equals("cv") ? new CvQueue(config.capacity) : new SemQueue(config.capacity);	
		
		// time in nanoseconds
		long startTime = System.nanoTime();

		//making my consumer threadz
		List<Thread> consumers = new ArrayList<>();

		for (int c = 0; c < config.consumers; c++) {
			consumers.add(startConsumer(queue, "C" + c, config));
		}

		// making the producer threads
		List<Thread> producers = new ArrayList<>();

		for (int p = 0; p < config.producers; p++) {
			producers.add(startProducer(queue, p, config));
		}

		for (Thread producer : producers) {
			producer.join();
		}

		for (int k=1; k <= config.consumers; k++) {
			queue.put("STOP" + k, "MAIN");
		}

		for (Thread consumer : consumers) {
			consumer.join();
		}

		// elapsed time
		long elapsedMs = (System.nanoTime() - startTime) / 1_000_000;
		
		// stats of job queue run 
		String summary = "mode=" + mode + "\n"
			+ "jobs=" + config.jobs + "\n"
			+ "produced=" + queue.produced + "\n"
			+ "dequeued=" + queue.dequeued + "\n"
			+ "completed=" + queue.completed + "\n"
			+ "result_sum=" + queue.resultSum + "\n"
			+ "max_occupancy=" + queue.maxOccupancy + "\n"
			+ "elapsed_ms=" + elapsedMs + "\n";
		
		Files.createDirectories(Path.of(outDir));
		queue.writeCsv(Path.of(outDir, "events.csv"));
		Files.writeString(Path.of(outDir, "summary.txt"), summary);
		System.out.print(summary);


		/* testing
		Config config = new Config();
		config.load("config/public.txt");
		*/
	}

}
