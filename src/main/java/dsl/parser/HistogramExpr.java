package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class HistogramExpr extends Plots {
    public HistogramExpr(ColumnName x, int line, int col) {
        super(x, null, line, col);
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        (this.getX()).validate(data);
        if (data.get((this.getX()).getName()) != "Num") {
            throw new ValidateException("Histogram requires the column to be numeric, found '" + (this.getX()).getName() + "' on line " + (this.getX()).getLine() + " col " + (this.getX()).getCol());
        }


    }
}
