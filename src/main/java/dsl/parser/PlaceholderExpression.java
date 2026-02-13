package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class PlaceholderExpression extends Expression {
    public PlaceholderExpression(int line, int col) {
        super(line, col);
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {

    }
}
