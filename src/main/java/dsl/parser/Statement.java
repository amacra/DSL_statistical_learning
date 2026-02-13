package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public abstract class Statement extends Node {
    public Statement(int line, int col) {
        super(line, col);
    }

    public void validate(Map<String, String> data) throws ValidateException {
        throw new ValidateException("Unspecified Statement type");
    }
}
