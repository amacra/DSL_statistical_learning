package dsl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class CodeExecutor {
    public static void execute(String RCode) {
        Path scriptPath = null;
        try {
            Files.createDirectories(Path.of("output"));
            scriptPath = Files.createTempFile(Path.of("output"), "dsl-script-", ".R");
            Files.writeString(scriptPath, RCode, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);

            ProcessBuilder pb = new ProcessBuilder(List.of("Rscript", scriptPath.toString()));
            pb.redirectErrorStream(true);
            Process process = pb.start();

            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            int exit = process.waitFor();
            if (exit != 0) {
                throw new RuntimeException("Rscript failed (exit " + exit + "): " + output);
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}
