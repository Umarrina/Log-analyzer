package academy.formatter;

public class FormatterFactory {
    public Formatter create(String format) {
        switch (format) {
            case "json": return new JSONFormatter();
            case "markdown": return new MarkdownFormatter();
            case "adoc": return new ADOCFormatter();
            default: throw new IllegalArgumentException();
        }
    }
}
