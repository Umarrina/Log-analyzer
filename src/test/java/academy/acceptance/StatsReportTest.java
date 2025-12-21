package academy.acceptance;

import static academy.Util.createComprehensiveTestLog;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.Application;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

public class StatsReportTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Сохранение статистики в формате JSON")
    void jsonTest() throws IOException {
        File logFile = createComprehensiveTestLog(tempDir);
        File outputFile = tempDir.resolve("output.json").toFile();

        String[] args = {
            "--path", logFile.getAbsolutePath(),
            "--format", "json",
            "--output", outputFile.getAbsolutePath()
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(0, exitCode);
        assertTrue(outputFile.exists());

        String content = Files.readString(outputFile.toPath());
        assertTrue(content.contains("\"files\""));
        assertTrue(content.contains("\"totalRequestsCount\""));
        assertTrue(content.contains("\"responseSizeInBytes\""));
    }

    @Test
    @DisplayName("Сохранение статистики в формате MARKDOWN")
    void markdownTest() throws IOException {
        File logFile = createComprehensiveTestLog(tempDir);
        File outputFile = tempDir.resolve("output.md").toFile();

        String[] args = {
            "--path", logFile.getAbsolutePath(),
            "--format", "markdown",
            "--output", outputFile.getAbsolutePath()
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(0, exitCode);
        assertTrue(outputFile.exists());

        String content = Files.readString(outputFile.toPath());
        assertTrue(content.contains("### Общая информация"));
        assertTrue(content.contains("### Запрашиваемые ресурсы"));
        assertTrue(content.contains("### Коды ответа"));
    }

    @Test
    @DisplayName("Сохранение статистики в формате ADOC")
    void adocTest() throws IOException {
        File logFile = createComprehensiveTestLog(tempDir);
        File outputFile = tempDir.resolve("output.ad").toFile();

        String[] args = {
            "--path", logFile.getAbsolutePath(),
            "--format", "adoc",
            "--output", outputFile.getAbsolutePath()
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(0, exitCode);
        assertTrue(outputFile.exists());

        String content = Files.readString(outputFile.toPath());
        assertTrue(content.contains("== Общая информация"));
        assertTrue(content.contains("== Запрашиваемые ресурсы"));
        assertTrue(content.contains("|==="));
    }
}
