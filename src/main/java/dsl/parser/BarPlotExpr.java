package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class BarPlotExpr extends Plots {
    public BarPlotExpr(ColumnName x, ColumnName groupBy, int line, int col) {
        super(x, groupBy, line, col);
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        (this.getX()).validate(data);
        if (this.getGroupBy() != null) {
            (this.getGroupBy()).validate(data);
            if (data.get((this.getGroupBy()).getName()) != "Text") {
                throw new ValidateException("The column to group by should be categorical, found '" + (this.getGroupBy()).getName() + "' on line " + (this.getGroupBy()).getLine() + " col " + (this.getGroupBy()).getCol());
            }
        }
    }
}
