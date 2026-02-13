package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class CountColumnsExpr extends Statistics {
    public CountColumnsExpr(int line, int col) {
        super(line, col);
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {

    }
}
