package academy.entity.statistics;

import java.io.Serializable;

public record ResponseSizeInBytes(double average, double max, double p95) implements Serializable {}
