import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
    private static final int[] MIN = {};
    private static final int[] MAX = {};

    private Config() {
        this.seed = v.get
    }

    public static Config load(Path file) {
    
    }

    public String toString() {

    }
}
	
