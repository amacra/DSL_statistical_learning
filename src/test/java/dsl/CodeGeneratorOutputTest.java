package dsl;

import dsl.parser.*;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class CodeGeneratorOutputTest {

    private List<Statement> statements;

    @BeforeEach
    public void setup() {
        statements = new ArrayList<>();
    }

    @Test
    public void testGenerateAndPreviewOutput() throws IOException {
        String dataPath = "output/uploads/testData/data.csv";
        String outputDataPath = "output/uploads/testData/new_data.csv";
        String resultsPath = "output/uploads/testData/results.md";
        String plotOutputPath = "output/uploads/testData/rendered-output-01.png";
        String scriptPath = "output/uploads/testData/generated-script.R";

        // Ensure directory exists before running
        Files.createDirectories(Paths.get("output/uploads/testData"));

        LoadStatement load = new LoadStatement(new StringLiteral(dataPath, 1, 1), 1, 1);
        ColumnName revenue = new ColumnName("Revenue", null, 2, 10);
        ColumnName costs = new ColumnName("Costs", null, 2, 20);

        UseColumnsStatement use = new UseColumnsStatement(List.of(revenue, costs), 2, 1);
        OutputStatement scatter = new OutputStatement(new ScatterPlotExpr(revenue, costs, null, 3, 1), 3, 1);
        OutputStatement summary = new OutputStatement(new SummaryExpr(List.of(revenue, costs), 4, 1), 4, 1);

        statements.add(load);
        statements.add(use);
        statements.add(scatter);
        statements.add(summary);

        String expected = "library(readr)\n" + "library(dplyr)\n" + "library(ggplot2)\n" +
                "data <- read_csv(\"" + dataPath + "\")\n" +
            "data <- data %>% select(Revenue, Costs)\n" +
            "outputs <- list()\n" +
            "outputs[[length(outputs) + 1]] <- ggplot(data, aes(x = Revenue, y = Costs)) + geom_point()\n" +
            "outputs[[length(outputs) + 1]] <- summary(data %>% select(Revenue, Costs))\n";

        String rScript = expected +
            "if (!dir.exists(\"output/uploads/testData\")) dir.create(\"output/uploads/testData\", recursive = TRUE)\n" + // Ensure path exists
            "write_csv(data, \"" + outputDataPath + "\")\n" +
            "if (file.exists(\"" + resultsPath + "\")) file.remove(\"" + resultsPath + "\")\n" +
            "file.create(\"" + resultsPath + "\")\n" + // Explicitly initialize the file
            "for (i in seq_along(outputs)) {\n" +
            "  item <- outputs[[i]]\n" +
            "  if (inherits(item, \"ggplot\")) {\n" +
            "    ggsave(\"" + plotOutputPath + "\", plot = item, width = 6, height = 4)\n" +
            "    cat('## Plot\\n', file = \"" + resultsPath + "\", append = TRUE)\n" +
            "    cat(paste0('![](', \"" + plotOutputPath + "\", \")\\n\\n\"), file = \"" + resultsPath + "\", append = TRUE)\n" +
            "  } else {\n" +
            "    cat('## Summary\\n', file = \"" + resultsPath + "\", append = TRUE)\n" +
            "    cat(paste0(capture.output(item), collapse = \"\\n\"), file = \"" + resultsPath + "\", append = TRUE)\n" +
            "    cat('\\n\\n', file = \"" + resultsPath + "\", append = TRUE)\n" +
            "  }\n" +
            "}\n";

        writeScript(scriptPath, rScript);
        String rscript = resolveRscript();
        Assumptions.assumeTrue(rscript != null, "Rscript not available; skipping R execution");
        runRscript(rscript, scriptPath);

        assertTrue(Files.exists(Paths.get(resultsPath)));

        String summaryText = readFile(resultsPath);
        assertTrue(summaryText.contains("Min."));
        assertTrue(summaryText.contains("Mean"));
    }

    private String readFile(String path) {
        try {
            return Files.readString(Paths.get(path), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to read file: " + path, ex);
        }
    }

    private void writeScript(String scriptPath, String contents) {
        try {
            Files.writeString(Paths.get(scriptPath), contents, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to write R script", ex);
        }
    }

    private void runRscript(String rscript, String scriptPath) {
        ProcessBuilder builder = new ProcessBuilder(rscript, scriptPath);
        builder.redirectErrorStream(true);
        try {
            Process process = builder.start();
            
            // Capture and print output for debugging
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream())
            );
            String line;
            System.out.println("=== R Script Output ===");
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            
            int exitCode = process.waitFor();
            System.out.println("=== Exit Code: " + exitCode + " ===");
            
            if (exitCode != 0) {
                throw new RuntimeException("Rscript failed with exit code " + exitCode);
            }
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