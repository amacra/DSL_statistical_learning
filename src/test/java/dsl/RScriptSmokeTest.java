package dsl;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RScriptSmokeTest {

    @Test
    public void testRScriptRunsOnSampleData() {
        String rscript = resolveRscript();
        Assumptions.assumeTrue(rscript != null, "Rscript not available; skipping R execution");

        int exitCode = runRscript(rscript, "output/uploads/testData/smoke-test.R");
        assertEquals(0, exitCode);
    }

    private int runRscript(String rscript, String scriptPath) {
        ProcessBuilder builder = new ProcessBuilder(rscript, scriptPath);
        builder.redirectErrorStream(true);
        try {
            Process process = builder.start();
            return process.waitFor();
        } catch (IOException | InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to run Rscript", ex);
        }
    }

    private String resolveRscript() {
        String configured = System.getenv("R_SCRIPT");
        if (configured != null && !configured.isBlank()) {
            return configured;
        }

        try {
            Process process = new ProcessBuilder("Rscript", "--version")
                    .redirectErrorStream(true)
                    .start();
            int exitCode = process.waitFor();
            return exitCode == 0 ? "Rscript" : null;
        } catch (IOException | InterruptedException ex) {
            Thread.currentThread().interrupt();
            return null;
        }
    }
}
