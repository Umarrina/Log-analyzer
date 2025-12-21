package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.Application;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

public class ArgumentValidationTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("На вход передан несуществующий локальный файл")
    void nonValidLocalFile() {
        String[] args = {
            "--path", "nonexistent.log",
            "--format", "json",
            "--output", tempDir.resolve("output.json").toString(),
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(2, exitCode);
    }

    @Test
    @DisplayName("На вход передан несуществующий удаленный файл")
    void nonValidRemoteFile() {
        String[] args = {
            "--path", "http://example.com/nonexistent.log",
            "--format", "json",
            "--output", tempDir.resolve("output.json").toString(),
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = ".docx")
    @DisplayName("На вход передан файл в неподдерживаемом формате")
    void incorrectFormatFile(String extension) throws IOException {
        File invalidFile = tempDir.resolve("test" + extension).toFile();
        invalidFile.createNewFile();

        String[] args = {
            "--path", invalidFile.getAbsolutePath(),
            "--format", "json",
            "--output", tempDir.resolve("output.json").toString(),
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"2025.01.01 10:30", "today"})
    @DisplayName("На вход переданы невалидные параметры --from / --to - {0}")
    void nonValidParameters(String from) throws IOException {
        File logFile = tempDir.resolve("test.log").toFile();
        logFile.createNewFile();
        String[] args = {
            "--path",
            logFile.getAbsolutePath(),
            "--format",
            "json",
            "--output",
            tempDir.resolve("output.json").toString(),
            "--from",
            from == null ? "" : from
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = "txt")
    @DisplayName("Результаты запрошены в неподдерживаемом формате {0}")
    void nonValidFormat(String format) {
        String[] args = {
            "--path",
            "test.log",
            "--format",
            format,
            "--output",
            tempDir.resolve("output.json").toString(),
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @MethodSource("test6ArgumentsSource")
    @DisplayName("По пути в аргументе --output указан файл с некоректным расширением")
    void nonValidExtention(String format, String output) {
        String[] args = {
            "--path", "test.log",
            "--format", format,
            "--output", output
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(2, exitCode);
    }

    @Test
    @DisplayName("По пути в аргументе --output уже существует файл")
    void outputFileExists() throws IOException {
        File existingFile = tempDir.resolve("existing.json").toFile();
        existingFile.createNewFile();

        String[] args = {
            "--path", "test.log",
            "--format", "json",
            "--output", existingFile.getAbsolutePath()
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--path", "--output", "--format", "-p", "-o", "-f"})
    @DisplayName("На вход не передан обязательный параметр \"{0}\"")
    void dontHaveNecessaryParameter(String argument) throws IOException {
        String[] args = createArgsWithout(argument);

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--input", "--filter"})
    @DisplayName("На вход передан неподдерживаемый параметр \"{0}\"")
    void nonValidParameter(String argument) {
        String[] args = {
            "--path",
            "test.log",
            "--format",
            "json",
            "--output",
            tempDir.resolve("output.json").toString(),
            argument,
            "value"
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(2, exitCode);
    }

    @Test
    @DisplayName("Значение параметра --from больше, чем значение параметра --to")
    void fromMoreThanTo() throws IOException {
        File logFile = tempDir.resolve("test.log").toFile();
        logFile.createNewFile();

        String[] args = {
            "--path", logFile.getAbsolutePath(),
            "--format", "json",
            "--output", tempDir.resolve("output.json").toString(),
            "--from", "2025-01-02",
            "--to", "2025-01-01"
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(2, exitCode);
    }

    private static Stream<Arguments> test6ArgumentsSource() {
        return Stream.of(
                Arguments.of("markdown", "./results.txt"),
                Arguments.of("json", "./results.md"),
                Arguments.of("adoc", "./results.ad1"));
    }

    private String[] createArgsWithout(String missingArgument) throws IOException {
        File logFile = tempDir.resolve("test.log").toFile();
        logFile.createNewFile();
        java.util.List<String> argsList = new java.util.ArrayList<>(java.util.Arrays.asList(
                "--path", logFile.getAbsolutePath(),
                "--format", "json",
                "--output", "output.json"));

        switch (missingArgument) {
            case "--path":
            case "-p":
                argsList.remove("--path");
                argsList.remove("test.log");
                break;
            case "--format":
            case "-f":
                argsList.remove("--format");
                argsList.remove("json");
                break;
            case "--output":
            case "-o":
                argsList.remove("--output");
                argsList.remove("output.json");
                break;
        }

        return argsList.toArray(new String[0]);
    }
}
