package dsl.parser;

import dsl.ValidateException;

import java.util.List;
import java.util.Map;

public class Program extends Node {
    private final List<Statement> statements;

    public Program(List<Statement> statements, int line, int column) {
        super(line, column);
        this.statements = statements;
    }

    public List<Statement> getStatements() {
        return statements;
    }

    public void validate(Map<String, String> data) throws ValidateException {
        for(Statement s : statements) {
            s.validate(data);
            if (s instanceof NewColumnStatement) {
                data = ((NewColumnStatement) s).addCol(data);
            } else if (s instanceof RenameStatement) {
                data = ((RenameStatement) s).renameCol(data);
            } else if (s instanceof DropColumnsStatement) {
                data = ((DropColumnsStatement) s).dropCol(data);
            }
        }
    }
}
