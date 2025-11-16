package academy.entity.statistics;

import java.io.Serializable;

public class ResponseCode implements Serializable {
    private int code;
    private int totalResponsesCount;

    public ResponseCode(int code, int totalRequestCount) {
        this.code = code;
        this.totalResponsesCount = totalRequestCount;
    }

    public int getCode() {
        return code;
    }

    public int getTotalResponsesCount() {
        return totalResponsesCount;
    }
}
