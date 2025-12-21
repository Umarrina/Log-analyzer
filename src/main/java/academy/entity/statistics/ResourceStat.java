package academy.entity.statistics;

import java.io.Serializable;

public record ResourceStat(String resource, int totalRequestCount) implements Serializable {}
