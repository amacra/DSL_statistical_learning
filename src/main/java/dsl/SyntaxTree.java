package dsl;

import java.util.List;
import dsl.parser.Program;
import dsl.parser.Statement;

public class SyntaxTree extends Program {
    public SyntaxTree() {
        super(new java.util.ArrayList<>(), 1, 1);
    }
    
    public SyntaxTree(List<Statement> statements, int line, int col) {
        super(statements, line, col);
    }
}
