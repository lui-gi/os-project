import java.util.concurrenct.atomic.AtomicInteger;
import java.util.concurrent.CyclicBarrier; // think i need this instead of sleep function
// forcing lost update (make both read old val b4 writing)

// remember " Do not rely on sleep, CPU speed, repeated lucky runs, or an atomic increment operation.
public class RaceForced {
	static AtomicInteger counter = new AtomicInteger(10);
}

