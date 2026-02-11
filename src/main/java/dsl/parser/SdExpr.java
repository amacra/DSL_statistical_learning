package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class SdExpr extends Statistics {
    private final ColumnName column;
    
    public SdExpr(ColumnName column, int line, int col) {
        super(line, col);
        this.column = column;
    }
    
    public ColumnName getColumn() {
        return column;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        column.validate(data);
        if(data.get(column.getName()) != "Num") {
            throw new ValidateException("Can only find sd of numeric columns, found '" + column.getName() + "' on line " + column.getLine() + " col " + column.getCol());
        }
    }
}
