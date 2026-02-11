package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public abstract class Statement extends Node {
    public Statement(int line, int col) {
        super(line, col);
    }

    public abstract void validate(Map<String, String> data) throws ValidateException;
}
