package academy.exception;

public class LogAnalyzerException extends RuntimeException {

    private final int exitCode;

    public LogAnalyzerException(String message, int exitCode) {
        super(message);
        this.exitCode = exitCode;
    }

    public int getExitCode() {
        return exitCode;
    }
}
