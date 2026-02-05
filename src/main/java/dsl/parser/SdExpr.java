package dsl.parser;

public class SdExpr extends Statistics {
    private final ColumnName column;
    
    public SdExpr(ColumnName column, int line, int col) {
        super(line, col);
        this.column = column;
    }
    
    public ColumnName getColumn() {
        return column;
    }
}
