package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class SortSpec extends Node {
    private final ColumnName column;
    private final boolean ascending;
    
    public SortSpec(ColumnName column, boolean ascending, int line, int col) {
        super(line, col);
        this.column = column;
        this.ascending = ascending;
    }
    
    public ColumnName getColumn() {
        return column;
    }
    
    public boolean isAscending() {
        return ascending;
    }

    public void validate(Map<String, String> data) throws ValidateException {
        column.validate(data);

    }
}
