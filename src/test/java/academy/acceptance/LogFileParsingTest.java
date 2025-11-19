package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.Application;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

public class LogFileParsingTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("На вход передан валидный локальный log-файл")
    void localFileProcessingTest() throws IOException {
        File logFile = createTestLogFile(
                "test.log",
                "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)\"",
                "93.180.71.3 - - [17/May/2015:08:05:23 +0000] \"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)\"");

        File outputFile = tempDir.resolve("output.json").toFile();

        String[] args = {
            "--path", logFile.getAbsolutePath(),
            "--format", "json",
            "--output", outputFile.getAbsolutePath(),
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(0, exitCode);
        assertEquals(true, outputFile.exists());
        assertEquals(true, outputFile.length() > 0);
    }

    @Test
    @DisplayName("На вход передан валидный удаленный log-файл")
    void remoteFileProcessingTest() {
        String url =
                "https://raw.githubusercontent.com/elastic/examples/master/Common%20Data%20Formats/nginx_logs/nginx_logs";

        File outputFile = tempDir.resolve("output.json").toFile();

        String[] args = {
            "--path", url, "--format", "json", "--output", outputFile.getAbsolutePath(),
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(0, exitCode);
        assertEquals(true, outputFile.exists());
        assertEquals(true, outputFile.length() > 0);
    }

    @Test
    @DisplayName("На вход передан валидный локальный log-файл, "
            + "часть строк в котором нужно отфильтровать по --from и --to")
    void localFileProcessingAndFilteringTest() throws IOException {
        File logFile = createTestLogFile(
                "test.log",
                "93.180.71.3 - - [15/May/2015:08:05:32 +0000] \"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)\"",
                "93.180.71.3 - - [17/May/2015:08:05:23 +0000] \"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)\"",
                "93.180.71.3 - - [19/May/2015:08:05:32 +0000] \"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)\"");

        File outputFile = tempDir.resolve("filtered_result.json").toFile();

        String[] args = {
            "--path", logFile.getAbsolutePath(),
            "--format", "json",
            "--output", outputFile.getAbsolutePath(),
            "--from", "2015-05-16",
            "--to", "2015-05-18"
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(0, exitCode);
        assertEquals(true, outputFile.exists());
        assertEquals(true, outputFile.length() > 0);
    }

    @Test
    @DisplayName("На вход передан локальный log-файл, часть строк в котором не подходит под формат")
    void damagedLocalFileProcessingTest() throws IOException {
        File logFile = createTestLogFile(
                "test.log",
                // first line is broke
                "93.180.71.3  - 15/May/2015:08:05:32 +0000 \"GET/downloads/product_1HTTP/1.1\" 3040 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)\"",
                "93.180.71.3 - - [17/May/2015:08:05:23 +0000] \"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)\"",
                "93.180.71.3 - - [19/May/2015:08:05:32 +0000] \"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)\"");

        File outputFile = tempDir.resolve("filtered_result.json").toFile();

        String[] args = {
            "--path", logFile.getAbsolutePath(),
            "--format", "json",
            "--output", outputFile.getAbsolutePath(),
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(0, exitCode);
        assertEquals(true, outputFile.exists());
        assertEquals(true, outputFile.length() > 0);
    }

    private File createTestLogFile(String filename, String... lines) throws IOException {
        File logFile = tempDir.resolve(filename).toFile();
        try (FileWriter writer = new FileWriter(logFile)) {
            for (String line : lines) {
                writer.write(line + "\n");
            }
        }
        return logFile;
    }
}
