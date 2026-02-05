package dsl.parser;

public class ScatterPlotExpr extends Plots {
    private final ColumnName y;
    
    public ScatterPlotExpr(ColumnName x, ColumnName y, ColumnName groupBy, int line, int col) {
        super(x, groupBy, line, col);
        this.y = y;
    }
    
    public ColumnName getY() {
        return y;
    }
}
