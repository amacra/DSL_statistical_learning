package dsl.parser;

import dsl.ValidateException;

import java.util.List;
import java.util.Map;

public class SummaryExpr extends Statistics {
    private final List<ColumnName> columns;
    
    public SummaryExpr(List<ColumnName> columns, int line, int col) {
        super(line, col);
        this.columns = columns;
    }
    
    public List<ColumnName> getColumns() {
        return columns;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        for (ColumnName cn : columns) {
            cn.validate(data);
        }

    }
}
