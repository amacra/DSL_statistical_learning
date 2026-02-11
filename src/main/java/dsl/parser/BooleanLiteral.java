package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class BooleanLiteral extends Literal {
    private final boolean value;
    
    public BooleanLiteral(boolean value, int line, int col) {
        super(line, col);
        this.value = value;
    }
    
    public boolean getValue() {
        return value;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {

    }
}
