import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// follows the config file 

public class Config { 
    public final int seed;
    public final int jobs;
    public final int producers;
    public final int consumers;
    public final int capacity;
    public final int delayMs;

    // still need to handle errors like misisng keys, out of range stuff, etc (on the rubric)
    // < handle errors here >
    //
    
    private static final String[] KEYS = {
        "seed", "jobs", "producers", "consumers", "capacity", "delay_ms"
    };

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
    public static Config load(Path file) {
        String[] lines;
        try {
            lines = Files.readAllLines(file).toArray(new String[0]);
        } catch (IOException e) {
            throw new IllegalArgumentException("cannot read file: " + e.getMessage());
        }

        int[] values = new int[KEYS.length];
        boolean[] seen = new boolean[KEYS.length];

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].strip();
            
            if (line.isEmpty() || line.startsWith('#')) {
                continue;
            }

            String where = "line " + (i+1) + ": ";
            int eq = line.indexOf('=');
            if (eq<0) {
                throw new IllegalArgumentException(where + "expected key=value pair, but got this instead: '" + line + "'");
            }

            String key = line.substring(0, eq).strip();
            String raw = line.substring(eq + 1).strip();

            int k = 0;
            while (k < KEYS.length && !KEYS[k].equals(key)) {
                k++;
            }

            if (k == KEYS.length) {
                throw new IllegalArgumentException(where + "unknown key: " + key);
            }

            if (seen[k]) {
                throw new IllegalArgumentException(where + "duplicate key: " + key);
            }

            int value;

            try {
                value = Integer.parseInt(raw);

            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(where + "value for '" + key + "' is not an integer: '" + raw + "'");
            }
            
            if (value < MIN[k] || value > MAX[k]) {
                throw new IllegalArgumentException(where + "value for '" + key + "' must be in range " + MIN[k] + " to " + MAX[k] + ", instead we got "+ value);
            }
            values[k] = value;
            seen[k] = true;
        }

        for (int k = 0; k < KEYS.length; k++) {
            if (!seen[k]) {
                throw new IllegalArgumentException("missing key '" + KEYS[k] + "'");

            }
        }
        return new Config(values);


    }

    // @Override i think
    public String toString() {
        return "seed=" + seed + " jobs=" + jobs + " producers=" + producers + " consumers=" + consumers + " capacity=" + capacity + " delay_ms=" + delay_ms;
    }
}
	
