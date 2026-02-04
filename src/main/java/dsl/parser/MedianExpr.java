package dsl.parser;

public class MedianExpr extends Statistics {
    private final ColumnName column;
    
    public MedianExpr(ColumnName column, int line, int col) {
        super(line, col);
        this.column = column;
    }
    
    public ColumnName getColumn() {
        return column;
    }
}
