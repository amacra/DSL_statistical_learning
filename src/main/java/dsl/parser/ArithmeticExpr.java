package dsl.parser;

import dsl.Token;
import dsl.TokenType;

public class ArithmeticExpr extends Operation {
    private final NumOperator op;
    private final Token operator;

    public NumOperator setOp(Token operator) {
        if (operator.getType() == TokenType.PLUS) {
            return NumOperator.PLUS;
        } else if (operator.getType() == TokenType.MINUS) {
            return NumOperator.MINUS;
        } else if (operator.getType() == TokenType.MULTIPLY) {
            return NumOperator.MULTIPLY;
        } else {
            return NumOperator.DIVIDE;
        }
    }
    
    public ArithmeticExpr(Expression left, Token operator, Expression right, int line, int col) {
        super(left, right, line, col);
        this.operator = operator;
        this.op = setOp(operator);
    }

    public ArithmeticExpr(Expression left, NumOperator op, Expression right, int line, int col) {
        super(left, right, line, col);
        this.operator = null;
        this.op = op;
    }
    
    public Token getOperator() {
        return operator;
    }

    public NumOperator getOp() {
        return op;
    }
}
