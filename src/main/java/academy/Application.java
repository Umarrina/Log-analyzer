package academy;

import academy.entity.source.FileSource;
import academy.entity.statistics.Statistics;
import academy.exception.LogAnalyzerException;
import academy.filter.DateFilter;
import academy.formatter.Formatter;
import academy.formatter.FormatterFactory;
import academy.io.WriteToFile;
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
    private final WriteToFile writeToFile = new WriteToFile();

    public static void main(String[] args) {
        debugArgs(Arrays.asList(args));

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
            writeToFile.writeToFile(formattedResult, output);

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
            Path inputFile = Path.of(path);
            if (!Files.exists(inputFile)) {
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
            throw new LogAnalyzerException("Output file for ADOC must have .ad extension", 2);
        }

        Path outputFile = Path.of(output);
        if (Files.exists(outputFile)) {
            throw new LogAnalyzerException("Output file already exists: " + output, 2);
        }

        Path parentDir = outputFile.getParent();

        if (parentDir != null) {
            if (!Files.exists(parentDir)) {
                throw new LogAnalyzerException("Output directory does not exist: " + parentDir.toAbsolutePath(), 2);
            }
            if (!Files.isWritable(parentDir)) {
                throw new LogAnalyzerException("Cannot write to directory: " + parentDir.toAbsolutePath(), 2);
            }
        } else {
            Path currentDir = Path.of(".").toAbsolutePath().normalize();
            if (!Files.isWritable(currentDir)) {
                throw new LogAnalyzerException("Cannot write to current directory", 2);
            }
        }

        if (from != null && from.trim().isEmpty()) {
            throw new LogAnalyzerException("from date cannot be null or empty", 2);
        } else if (to != null && to.trim().isEmpty()) {
            throw new LogAnalyzerException("to date cannot be null or empty", 2);
        }
        if (from != null && to != null) {
            try {
                LocalDate fromDate = LocalDate.parse(from.trim());
                LocalDate toDate = LocalDate.parse(to.trim());
                if (fromDate.isAfter(toDate)) {
                    throw new LogAnalyzerException("From date cannot be after to date", 2);
                }
            } catch (DateTimeParseException e) {
                throw new LogAnalyzerException("Invalid date format. Use ISO8601 format (YYYY-MM-DD)", 2);
            }
        }

        logger.debug("Parameters validation passed");
    }

    // Note: нужно только для отладки, удалить в случае ненадобности
    @Deprecated(forRemoval = true)
    private static void debugArgs(List<String> args) {
        var argsPerParam = getArgumentsPerParameter(args);
        System.out.printf("Входные параметры программы: %s%n", argsPerParam);

        logPaths("Пути к лог-файлам", argsPerParam, "p", "path");
        logPaths("Пути к отчетам", argsPerParam, "o", "output");
    }

    private static Map<String, List<String>> getArgumentsPerParameter(List<String> args) {
        var argsPerParameter = new HashMap<String, List<String>>();
        argsPerParameter.put(UNDEFINED_PARAMETER, new ArrayList<>());

        var queue = new ArrayDeque<>(args);
        String currentParameter = null;
        while (!queue.isEmpty()) {
            var element = queue.removeFirst();
            if (element.startsWith("-")) {
                currentParameter = element.startsWith("--") ? element.substring(2) : element.substring(1);
                argsPerParameter.putIfAbsent(currentParameter, new ArrayList<>());
            } else {
                argsPerParameter
                        .get(Optional.ofNullable(currentParameter).orElse(UNDEFINED_PARAMETER))
                        .add(element);
            }
        }

        return argsPerParameter;
    }

    private static void logPaths(String description, Map<String, List<String>> argsPerParam, String... params) {
        var paths = new ArrayList<String>();
        for (var param : params) {
            paths.addAll(argsPerParam.getOrDefault(param, List.of()));
        }
        System.out.printf(
                "%s: %s%n",
                description,
                paths.stream()
                        .map(it -> it.contains("*")
                                ? "glob: " + it
                                : "path: %s, exists: %s".formatted(it, Files.exists(Path.of(it))))
                        .collect(Collectors.joining(";")));
    }
}
