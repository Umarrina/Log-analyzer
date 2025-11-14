package academy.entity.statistics;

public class ResponseSizeInBytes {
    private double average;
    private long max;
    private double p95;

    public ResponseSizeInBytes(double average, long max, double p95) {
        this.average = average;
        this.max = max;
        this.p95 = p95;
    }
}
