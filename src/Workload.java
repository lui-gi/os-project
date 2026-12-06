public class Workload {
    private Workload() {}

    // as per proj doc
    // payload=(37*j + 11*seed) mod 1000
    public static long payload(int j, int seed) {
        return (37L * j + 11L * seed) % 1000;
    }

    //units = 1 + ((j + seed) mod 5)
    public static int units(int j, int seed) {
        return 1 + ((j + seed) % 5);
    }

    //result = payload*units + j
    public static long result(int j, int seed) {
        return payload(j, seed) * units(j, seed) + j;
    }

    // finish making the real job ids, remember they r owned by producer p
    // also producer p: p+1, p+1+producers, and this goes all the way up to num jobs
    public static int[] ownedJobs() {

    }
}
