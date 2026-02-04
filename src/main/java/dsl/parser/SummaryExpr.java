package dsl.parser;

import java.util.List;

public class SummaryExpr extends Statistics {
    private final List<ColumnName> columns;
    
    public SummaryExpr(List<ColumnName> columns, int line, int col) {
        super(line, col);
        this.columns = columns;
    }
    
    public List<ColumnName> getColumns() {
        return columns;
    }
}
