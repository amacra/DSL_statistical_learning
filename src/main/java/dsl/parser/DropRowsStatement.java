package dsl.parser;

import dsl.Token;
import dsl.ValidateException;

import java.util.Map;

//condition must be ComparisonExpr or LogicalExpr where the subexpressions are also these 3 options.
public class DropRowsStatement extends Statement {
    private final Token dropToken;
    private final Token rowsToken;
    private final Token whereToken;
    private final Expression condition;
    
    public DropRowsStatement(Token dropToken, Token rowsToken, Token whereToken, 
                             Expression condition, int line, int col) {
        super(line, col);
        this.dropToken = dropToken;
        this.rowsToken = rowsToken;
        this.whereToken = whereToken;
        this.condition = condition;
    }

    public DropRowsStatement(Expression condition, int line, int col) {
        super(line, col);
        this.dropToken = null;
        this.rowsToken = null;
        this.whereToken = null;
        this.condition = condition;
    }
    
    public Token getDropToken() {
        return dropToken;
    }
    
    public Token getRowsToken() {
        return rowsToken;
    }
    
    public Token getWhereToken() {
        return whereToken;
    }
    
    public Expression getCondition() {
        return condition;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        if (!((condition instanceof ComparisonExpr) || (condition instanceof LogicalExpr))) {
            throw new ValidateException("Invalid Drop condition, line " + this.getLine() + " col " + this.getCol());
        }
        condition.validate(data);

    }
}
