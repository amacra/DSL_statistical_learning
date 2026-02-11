package dsl.parser;

import dsl.Token;
import dsl.TokenType;
import dsl.ValidateException;

import java.util.Map;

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

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        if (!((this.getLeft() instanceof LogicalExpr) || (this.getLeft() instanceof ComparisonExpr) || (this.getLeft() instanceof BooleanLiteral) || (this.getLeft() instanceof ParameterReference)) || !((this.getRight() instanceof LogicalExpr) || (this.getRight() instanceof ComparisonExpr) || (this.getRight() instanceof BooleanLiteral) || (this.getRight() instanceof ParameterReference))) {
            throw new ValidateException("Both sides of a logical operation must evaluate to a boolean value, line " + this.getLine() + " col " + this.getCol());
        }
        this.getLeft().validate(data);
        this.getRight().validate(data);

    }
}
