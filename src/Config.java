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

    public static Config load(Path file) {
        String[] lines;
        try {
            lines = Files.readAllLines(file).toArray(new String[0]);
        } catch (IOException e) {
            throw new IllegalArgumentException("cannot read file: " + e.getMessage());
        }
    }

    public String toString() {

    }
}
	
