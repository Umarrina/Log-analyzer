package academy.acceptance;

import static academy.Util.createComprehensiveTestLog;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.Application;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

public class StatsCalculationTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Расчет статистики на основании локального log-файла")
    void happyPathTest() throws IOException {
        File logFile = createComprehensiveTestLog(tempDir);
        File outputFile = tempDir.resolve("stats.json").toFile();

        String[] args = {
            "--path", logFile.getAbsolutePath(),
            "--format", "json",
            "--output", outputFile.getAbsolutePath()
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(0, exitCode);
        assertTrue(outputFile.exists());
        assertTrue(outputFile.length() > 0);

        String content = java.nio.file.Files.readString(outputFile.toPath());
        assertTrue(content.contains("\"totalRequestsCount\""));
        assertTrue(content.contains("\"resources\""));
        assertTrue(content.contains("\"responseCodes\""));
    }
}
