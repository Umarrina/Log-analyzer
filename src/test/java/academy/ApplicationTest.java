package academy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

public class ApplicationTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Базовая проверка работоспособности программы")
    void happyPathTest() throws IOException {
        File logFile = createComprehensiveTestLog();

        File outputFile = tempDir.resolve("output.json").toFile();

        String[] args = {
            "--path", logFile.getAbsolutePath(),
            "--format", "json",
            "--output", outputFile.getAbsolutePath()
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(0, exitCode, "Программа должна завершиться с кодом 0");
        assertTrue(outputFile.exists(), "Выходной файл должен быть создан");
        assertTrue(outputFile.length() > 0, "Выходной файл не должен быть пустым");
    }

    private File createComprehensiveTestLog() throws IOException {
        File logFile = tempDir.resolve("comprehensive.log").toFile();
        try (FileWriter writer = new FileWriter(logFile)) {
            writer.write(
                    "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)\"\n");
            writer.write(
                    "46.4.66.76 - - [17/May/2015:08:05:45 +0000] \"GET /downloads/product_1 HTTP/1.1\" 404 318 \"-\" \"Debian APT-HTTP/1.3 (1.0.1ubuntu2)\"\n");
            writer.write(
                    "80.91.33.133 - - [17/May/2015:09:05:32 +0000] \"GET /downloads/product_1 HTTP/1.0\" 404 340 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.16)\"\n");
            writer.write(
                    "37.26.93.214 - - [17/May/2015:08:05:52 +0000] \"GET /downloads/product_2 HTTP/1.1\" 200 3318 \"-\" \"Go 1.1 package http\"\n");
        }
        return logFile;
    }
}
