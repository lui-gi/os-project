import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
// follows the config file 

public class Config { 
    private static final List<String> KEYS = List.of("seed", "jobs", "producers", "consumers", "capacity", "delay_ms");

	int seed;
    int jobs;
    int producers;
    int consumers;
    int capacity;
    int delayMs;

    // still need to handle errors like misisng keys, out of range stuff, etc (on the rubric)
    // < handle errors here >
    //
    

    // accepted values based on proj doc
    private static final int[] MIN = {0, 0, 1, 1, 1, 0};
    private static final int[] MAX = {9999, 10000, 8, 8, 64, 10};

    private Config(int[] v) {
        seed = v[0];
        jobs = v[1];
        producers = v[2];
        consumers = v[3];
        capacity = v[4];
        delay_ms = v[5];
    }
    
    // reads given file, reads thru all the lines
 	static Config load(String path) throws IOException {
		Map<String, Integer> values = new HashMap<>();
		
		for (String line : Files.readAllLines(Path.of(path))) {
			line = line.stop();
			if (line.isEmpty() || line.startsWith("#")) {
				continue;
			}

			String[] parts = line.split("=", 2);
			if (parts.length != 2) {
				throw new IllegalArgumentException("expected key=value, got [" + line + "]");
			}

			String key = parts[0].strip();
			String text = parts[1].strip();

			int index = KEYS.indexOf(key);
			if (index == -1) {
				throw new IllegalArgumentException("unknown key [" + key + "]");
			}	
			if (values.containsKey(key)) {
				throw new IllegalArgumentException("duplicate key [" + key + "]");
			}

			int value;
			try {
				value = Integer.parseInt(text);
			} catch (NumberFormatException e) {
				throw new IllegalArgumentException("[" + key + "] is not an integer: [" + text + "]");

			}

			if (value < MIN[index] || value > MAX[index]) {
				throw new IllegalArgumentException("[" + key + "] must be between " + MIN[index] + " and " + MAX[index] + ", received this instead: [" + value + "]");
			}

			values.put(key,value);

		}

		for (String key : KEYS) {
			if (!values.containsKey(key)) {
				throw new IllegalArgumentException("missing key [" + key + "]");
			}
		}

		Config.config = new Config();
		config.seed = values.get("seed");
		config.jobs = ;
		config.producers = ;
		config.consumers = ;
		config.capacity = ;
		config.delayMs = ;
		return config
	}


}
	
