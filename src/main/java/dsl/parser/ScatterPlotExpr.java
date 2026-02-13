package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class ScatterPlotExpr extends Plots {
    private final ColumnName y;
    
    public ScatterPlotExpr(ColumnName x, ColumnName y, ColumnName groupBy, int line, int col) {
        super(x, groupBy, line, col);
        this.y = y;
    }
    
    public ColumnName getY() {
        return y;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        (this.getX()).validate(data);
        y.validate(data);
        if (data.get((this.getX()).getName()) != "Num") {
            throw new ValidateException("Scatter plot should plot [Numeric Column] vs [Numeric Column], found '" + (this.getX()).getName() + "' on line " + (this.getX()).getLine() + " col " + (this.getX()).getCol());
        }
        if (data.get(y.getName()) != "Num") {
            throw new ValidateException("Scatter plot should plot [Numeric Column] vs [Numeric Column], found '" + y.getName() + "' on line " + y.getLine() + " col " + y.getCol());
        }
        if (this.getGroupBy() != null) {
            (this.getGroupBy()).validate(data);
            if (data.get((this.getGroupBy()).getName()) != "Text") {
                throw new ValidateException("The column to group by should be categorical, found '" + (this.getGroupBy()).getName() + "' on line " + (this.getGroupBy()).getLine() + " col " + (this.getGroupBy()).getCol());
            }
        }

    }
}
