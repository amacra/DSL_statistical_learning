package dsl.parser;

public abstract class Plots extends Expression {
    private final ColumnName x;
    // output scatter plot of 'Revenue' vs 'Costs' by 'Region'
    // so in this case groupBy contains the 'Region' column
    private final ColumnName groupBy;
    
    public Plots(ColumnName x, ColumnName groupBy, int line, int col) {
        super(line, col);
        this.x = x;
        this.groupBy = groupBy;
    }
    
    public ColumnName getX() {
        return x;
    }
    
    public ColumnName getGroupBy() {
        return groupBy;
    }
}
