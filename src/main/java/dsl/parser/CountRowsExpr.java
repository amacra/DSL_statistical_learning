package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class CountRowsExpr extends Statistics {
    private final Expression cond;
    
    public CountRowsExpr(Expression cond, int line, int col) {
        super(line, col);
        this.cond = cond;
    }
    
    public Expression getCond() {
        return cond;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        if (cond != null) {
            if (!((cond instanceof LogicalExpr) || (cond instanceof ComparisonExpr) || (cond instanceof PlaceholderExpression))) {
                throw new ValidateException("Count Rows expression must evaluate to a boolean value, line " + this.getLine() + " col " + this.getCol());
            }
            cond.validate(data);
        }

    }
}
