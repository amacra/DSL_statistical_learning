package dsl;

import dsl.parser.Program;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PipelineService {
    private static final Path REPORT_PATH = Path.of("output/public/report.md");

    public static String runPipeline(String dslText) throws Exception {
        // call parser to get AST
        SyntaxTree ast = DslParseService.parseToTree(dslText);

        // pass to validator
        Validator v = new Validator(ast);
        ValidatedAST validAST = v.validate();

        // now we have the validated AST
        // we need to get the Program
        Program validatedProgram = validAST.getProgram();

        // create the directory to store output
        Files.createDirectories(Path.of("output/public/plots"));
        String outputDataPath = Path.of("output/public/data.csv").toString();
        String resultsPath = REPORT_PATH.toString();

        // pass validated program to code generator
        CodeGenerator g = new CodeGenerator();
        String rCode = g.generateProduction(validatedProgram, outputDataPath, resultsPath);

        // run code and generate results
        CodeExecutor.execute(rCode);

        // Now the results should be in the output/public/... directory and can be served by the server
        if (!Files.exists(REPORT_PATH)) {
            throw new IllegalStateException("Report was not generated at: " + REPORT_PATH.toAbsolutePath());
        }

        // Return the Markdown file to be rendered
        return Files.readString(REPORT_PATH, StandardCharsets.UTF_8);
    }
}
