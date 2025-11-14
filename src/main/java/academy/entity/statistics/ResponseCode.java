package academy.entity.statistics;

public class ResponseCode {
    private int code;
    private int totalRequestCount;

    public ResponseCode(int code, int totalRequestCount) {
        this.code = code;
        this.totalRequestCount = totalRequestCount;
    }
}
