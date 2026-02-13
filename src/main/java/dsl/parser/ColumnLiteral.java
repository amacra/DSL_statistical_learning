package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class ColumnLiteral extends Literal {
    private final String name;
    
    public ColumnLiteral(String name, int line, int col) {
        super(line, col);
        this.name = name;
    }
    
    public String getName() {
        return name;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {

    }
}
