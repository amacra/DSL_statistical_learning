package dsl.parser;

import dsl.Token;
import dsl.TokenType;

public class ComparisonExpr extends Operation {
    private final CompOperator op;
    private final Token operator;

    public CompOperator setOp(Token operator) {
        if (operator.getType() == TokenType.EQUALS) {
            return CompOperator.EQUALS;
        } else if (operator.getType() == TokenType.NOT_EQUALS) {
            return CompOperator.NOT_EQUALS;
        } else if (operator.getType() == TokenType.GREATER_EQUAL) {
            return CompOperator.GREATER_EQUAL;
        } else if (operator.getType() == TokenType.GREATER_THAN) {
            return CompOperator.GREATER_THAN;
        } else if (operator.getType() == TokenType.LESS_THAN) {
            return CompOperator.LESS_THAN;
        } else {
            return CompOperator.LESS_EQUAL;
        }

    }
    
    public ComparisonExpr(Expression left, Token operator, Expression right, int line, int col) {
        super(left, right, line, col);
        this.operator = operator;
        this.op = setOp(operator);
    }

    public ComparisonExpr(Expression left, CompOperator op, Expression right, int line, int col) {
        super(left, right, line, col);
        this.operator = null;
        this.op = op;
    }
    
    public Token getOperator() {
        return operator;
    }

    public CompOperator getOp() {
        return op;
    }
}
