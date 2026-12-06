// using fifo queue for jobs
public class JobRecord {
    private final int jobId;
    private final int stopIndex;

    private JobRecord(int jobId, int stopIndex) {
        this.jobId = jobId;
        this.stopIndex = stopIndex;
    }

    public statuc JobRecord job() {}

    public static JobRecord stop() {}

    public boolean isStop() {}

    public int jobId() {}

    public String label() {}
}
