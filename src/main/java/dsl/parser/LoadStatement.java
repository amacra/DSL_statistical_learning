package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class LoadStatement extends Statement {
    private final StringLiteral path;
    
    public LoadStatement(StringLiteral path, int line, int col) {
        super(line, col);
        this.path = path;
    }
    
    public StringLiteral getPath() {
        return path;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {

    }
}
