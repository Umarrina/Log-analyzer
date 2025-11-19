package academy.formatter;

import academy.exception.LogAnalyzerException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FormatterFactory {
    private static final Logger logger = LogManager.getLogger(FormatterFactory.class);

    public Formatter create(String format) {
        logger.info("Creating formatter for format: {}", format);

        switch (format) {
            case "json":
                logger.debug("Creating JSON formatter");
                return new JSONFormatter();
            case "markdown":
                logger.debug("Creating Markdown formatter");
                return new MarkdownFormatter();
            case "adoc":
                logger.debug("Creating ADOC formatter");
                return new ADOCFormatter();
            default:
                logger.error("Unsupported format requested: {}", format);
                throw new LogAnalyzerException("Unsupported format: " + format, 2);
        }
    }
}
