package academy.entity.statistics;

import java.io.Serializable;

public record ResourceStat(String resource, int totalRequestsCount) implements Serializable {}
