package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public abstract class Expression extends Node {
    public Expression(int line, int col) {
        super(line, col);
    }

    public void validate(Map<String, String> data) throws ValidateException {
        throw new ValidateException("Unspecified Expression Type.");
    }
}
