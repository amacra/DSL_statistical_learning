package dsl.parser;

import java.util.List;

public class Program extends Node {
    private final List<Statement> statements;

    public Program(List<Statement> statements, int line, int column) {
        super(line, column);
        this.statements = statements;
    }

    public List<Statement> getStatements() {
        return statements;
    }
}
