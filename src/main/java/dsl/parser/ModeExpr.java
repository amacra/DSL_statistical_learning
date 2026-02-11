package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class ModeExpr extends Statistics {
    private final ColumnName column;
    
    public ModeExpr(ColumnName column, int line, int col) {
        super(line, col);
        this.column = column;
    }
    
    public ColumnName getColumn() {
        return column;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        column.validate(data);

    }
}
