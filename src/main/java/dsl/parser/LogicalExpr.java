package dsl.parser;

import dsl.Token;
import dsl.TokenType;

public class LogicalExpr extends Operation {
    private final LogicalOperator op;
    private final Token operator;

    public LogicalOperator setOp(Token operator) {
        if (operator.getType() == TokenType.AND) {
            return LogicalOperator.AND;
        } else {
            return LogicalOperator.OR;
        }

    }
    
    public LogicalExpr(Expression left, Token operator, Expression right, int line, int col) {
        super(left, right, line, col);
        this.operator = operator;
        this.op = setOp(operator);
    }

    public LogicalExpr(Expression left, LogicalOperator op, Expression right, int line, int col) {
        super(left, right, line, col);
        this.operator = null;
        this.op = op;
    }
    
    public Token getOperator() {
        return operator;
    }

    public LogicalOperator getOp() {
        return op;
    }
}
