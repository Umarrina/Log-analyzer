package academy.entity.statistics;

import java.io.Serializable;

public class ResponseSizeInBytes implements Serializable {
    private double average;
    private double max;
    private double p95;

    public ResponseSizeInBytes(double average, double max, double p95) {
        this.average = average;
        this.max = max;
        this.p95 = p95;
    }

    public double getAverage() {
        return average;
    }

    public double getMax() {
        return max;
    }

    public double getP95() {
        return p95;
    }
}
