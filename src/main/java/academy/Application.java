package academy;

import academy.entity.statistics.Statistics;
import academy.exception.LogAnalyzerException;
import academy.formatter.Formatter;
import academy.formatter.FormatterFactory;
import academy.io.ReadFromFile;
import academy.io.WriteToFile;
import java.io.File;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(name = "Application Example", version = "Example 1.0", mixinStandardHelpOptions = true)
public class Application implements Runnable {

    private static final Logger logger = LogManager.getLogger(Application.class);

    private final FormatterFactory formatterFactory = new FormatterFactory();
    private ReadFromFile readFromFile;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }

    @CommandLine.Option(names = {"-p", "--path"})
    private String path;

    @CommandLine.Option(names = {"-f", "--format"})
    private String format;

    @CommandLine.Option(names = {"-o", "--output"})
    private String output;

    @CommandLine.Option(names = "--from")
    private String from;

    @CommandLine.Option(names = "--to")
    private String to;

    @Override
    public void run() {

        try {
            validateParameters();

            Formatter formatter = formatterFactory.create(format);
            ReadFromFile readFromFile = new ReadFromFile();
            Statistics statistics = readFromFile.readSources(path, from, to);

            String formattedString = formatter.format(statistics);

            WriteToFile fileWriter = new WriteToFile();
            fileWriter.writeToFile(formattedString, output);

        } catch (LogAnalyzerException e) {
            throw new CommandLine.ParameterException(new CommandLine(this), e.getMessage(), e);
        } catch (Exception e) {
            throw new CommandLine.ExecutionException(new CommandLine(this), "Unexpected error: " + e.getMessage(), e);
        }
    }

    private void validateParameters() {
        logger.debug("Validating parameters");

        if (path == null
                || path.isEmpty()
                || format == null
                || format.isEmpty()
                || output == null
                || output.isEmpty()) {
            throw new LogAnalyzerException("Necessary parameter is null", 2);
        }

        if (!path.startsWith("http") && !path.contains("*")) {
            File inputFile = new File(path);
            if (!inputFile.exists()) {
                throw new LogAnalyzerException("File not found: " + path, 2);
            }
            if (!path.endsWith(".txt") && !path.endsWith(".log")) {
                throw new LogAnalyzerException("Unsupported file format: " + path, 2);
            }
        }

        if (!format.equals("json") && !format.equals("markdown") && !format.equals("adoc")) {
            throw new LogAnalyzerException("Unsupported format: " + format, 2);
        }

        if (format.equals("json") && !output.endsWith(".json")) {
            throw new LogAnalyzerException("Output file for JSON must have .json extension", 2);
        }
        if (format.equals("markdown") && !output.endsWith(".md")) {
            throw new LogAnalyzerException("Output file for Markdown must have .md extension", 2);
        }
        if (format.equals("adoc") && !output.endsWith(".ad")) {
            throw new LogAnalyzerException("Output file for ADOC must have .adoc extension", 2);
        }

        java.io.File outputFile = new java.io.File(output);
        if (outputFile.exists()) {
            throw new LogAnalyzerException("Output file already exists: " + output, 2);
        }

        if (!outputFile.getParentFile().exists() || !outputFile.getParentFile().canWrite()) {
            throw new LogAnalyzerException("Cannot write to directory: " + outputFile.getParent(), 2);
        }

        if (from != null && to != null) {
            try {
                java.time.LocalDate fromDate = java.time.LocalDate.parse(from);
                java.time.LocalDate toDate = java.time.LocalDate.parse(to);
                if (fromDate.isAfter(toDate)) {
                    throw new LogAnalyzerException("From date cannot be after to date", 2);
                }
            } catch (java.time.format.DateTimeParseException e) {
                throw new LogAnalyzerException("Invalid date format. Use ISO8601 format (YYYY-MM-DD)", 2);
            }
        }

        logger.debug("Parameters validation passed");
    }
}
