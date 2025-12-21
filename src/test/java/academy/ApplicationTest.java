package academy;

import static academy.Util.createComprehensiveTestLog;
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
        File logFile = createComprehensiveTestLog(tempDir);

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


}
