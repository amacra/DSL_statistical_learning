package dsl.parser;

import dsl.Token;

public class ArithmeticExpr extends Operation {
    private final Token operator;
    
    public ArithmeticExpr(Expression left, Token operator, Expression right, int line, int col) {
        super(left, right, line, col);
        this.operator = operator;
    }
    
    public Token getOperator() {
        return operator;
    }
}
