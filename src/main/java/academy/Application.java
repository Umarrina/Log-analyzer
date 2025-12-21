package academy;

import academy.entity.source.FileSource;
import academy.entity.statistics.Statistics;
import academy.exception.LogAnalyzerException;
import academy.filter.DateFilter;
import academy.formatter.Formatter;
import academy.formatter.FormatterFactory;
import academy.io.FileWriter;
import academy.parser.LogParser;
import academy.processor.LogProcessor;
import academy.resolver.FileResolver;
import academy.statistics.StatisticsAggregator;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(name = "Application Example", version = "Example 1.0", mixinStandardHelpOptions = true)
public class Application implements Runnable {

    private static final String UNDEFINED_PARAMETER = "undefined";

    private static final Logger logger = LogManager.getLogger(Application.class);

    private final FormatterFactory formatterFactory = new FormatterFactory();
    private final FileWriter fileWriter = new FileWriter();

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
            logger.debug("Validating parameters");
            validateNecessaryParameters();
            validatePathParameters();
            validateFormatParameters();
            logger.debug("Parameters validation passed");

            DateFilter dateFilter = DateFilter.create(from, to);
            FileResolver fileResolver = new FileResolver();
            StatisticsAggregator aggregator = new StatisticsAggregator();
            LogParser parser = new LogParser();
            LogProcessor processor = new LogProcessor(aggregator, parser);
            Formatter formatter = formatterFactory.create(format);

            List<FileSource> sources = fileResolver.resolve(path);

            processor.processSources(sources, dateFilter);

            List<String> fileNames = sources.stream().map(FileSource::getName).collect(Collectors.toList());
            Statistics statistics = aggregator.buildStatistics(fileNames);

            String formattedResult = formatter.format(statistics);
            fileWriter.writeToFile(formattedResult, output);

        } catch (LogAnalyzerException e) {
            throw new CommandLine.ParameterException(new CommandLine(this), e.getMessage(), e);
        } catch (Exception e) {
            throw new CommandLine.ExecutionException(new CommandLine(this), "Unexpected error: " + e.getMessage(), e);
        }
    }

    private void validateNecessaryParameters() {
        logger.debug("Validating parameters");

        if (path == null
            || path.isEmpty()
            || format == null
            || format.isEmpty()
            || output == null
            || output.isEmpty()) {
            throw new LogAnalyzerException("Necessary parameter is null", 2);
        }
    }

    private void validatePathParameters() {
        if (!path.startsWith("http") && !path.contains("*")) {
            Path inputFile = Path.of(path);
            if (!Files.exists(inputFile)) {
                throw new LogAnalyzerException("File not found: " + path, 2);
            }
            if (!path.endsWith(".txt") && !path.endsWith(".log")) {
                throw new LogAnalyzerException("Unsupported file format: " + path, 2);
            }
        }
    }

    private void validateFormatParameters() {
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
            throw new LogAnalyzerException("Output file for ADOC must have .ad extension", 2);
        }
    }
}
