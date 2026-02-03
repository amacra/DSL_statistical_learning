package dsl.parser;

import dsl.Token;

public class LogicalExpr extends Operation {
    private final Token operator;
    
    public LogicalExpr(Expression left, Token operator, Expression right, int line, int col) {
        super(left, right, line, col);
        this.operator = operator;
    }
    
    public Token getOperator() {
        return operator;
    }
}
