package dsl;

import dsl.parser.Program;

public class ValidatedAST {
    private final Program program;

    public ValidatedAST(SyntaxTree tree) {
        this.program = new Program(tree.getStatements(), 0, 0);
    }

    public ValidatedAST(Program program) {
        this.program = program;
    }

    public Program getProgram() {
        return program;
    }
}
