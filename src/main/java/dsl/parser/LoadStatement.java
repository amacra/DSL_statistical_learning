package dsl.parser;

public class LoadStatement extends Statement {
    private final StringLiteral path;
    
    public LoadStatement(StringLiteral path, int line, int col) {
        super(line, col);
        this.path = path;
    }
    
    public StringLiteral getPath() {
        return path;
    }
}
