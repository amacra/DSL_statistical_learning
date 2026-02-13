package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class StringLiteral extends Literal {
    private final String string;
    
    public StringLiteral(String string, int line, int col) {
        super(line, col);
        this.string = string;
    }
    
    public String getString() {
        return string;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {

    }
}
