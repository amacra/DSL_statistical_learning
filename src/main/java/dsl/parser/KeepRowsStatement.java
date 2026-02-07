package dsl.parser;

import dsl.Token;

//condition must be ComparisonExpr, BooleanLiteral, or LogicalExpr where the subexpressions are also these 3 options.
public class KeepRowsStatement extends Statement {
    private final Token keepToken;
    private final Token rowsToken;
    private final Token whereToken;
    private final Expression condition;
    
    public KeepRowsStatement(Token keepToken, Token rowsToken, Token whereToken, 
                             Expression condition, int line, int col) {
        super(line, col);
        this.keepToken = keepToken;
        this.rowsToken = rowsToken;
        this.whereToken = whereToken;
        this.condition = condition;
    }

    public KeepRowsStatement(Expression condition, int line, int col) {
        super(line, col);
        this.keepToken = null;
        this.rowsToken = null;
        this.whereToken = null;
        this.condition = condition;
    }
    
    public Token getKeepToken() {
        return keepToken;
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
}
