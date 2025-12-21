package academy.entity.statistics;

import java.io.Serializable;

public record ResponseCode(int code, int totalResponsesCount) implements Serializable {}

