package dsl;

import dsl.parser.Program;

public class Validator {
    private final Program program;

    public Validator(SyntaxTree tree) {
        this.program = new Program(tree.getStatements(), 0, 0);
    }

    public Validator(Program program) {
        this.program = program;
    }

    //not yet implemented
    public ValidatedAST validate() throws ValidateException {
        return new ValidatedAST(program);
    }
}
