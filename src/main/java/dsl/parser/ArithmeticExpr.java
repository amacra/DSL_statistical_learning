package dsl.parser;

import dsl.Token;
import dsl.TokenType;
import dsl.ValidateException;

import java.util.Map;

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

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        if (!((this.getLeft() instanceof ColumnName) || (this.getLeft() instanceof ArithmeticExpr) || (this.getLeft() instanceof NumberLiteral) || (this.getLeft() instanceof ParameterReference))) {
            throw new ValidateException("Invalid type for Arithmetic Expression on line " + this.getLeft().getLine() + " col " + this.getLeft().getCol());
        }
        if (!((this.getRight() instanceof ColumnName) || (this.getRight() instanceof ArithmeticExpr) || (this.getRight() instanceof NumberLiteral) || (this.getRight() instanceof ParameterReference))) {
            throw new ValidateException("Invalid type for Arithmetic Expression on line " + this.getRight().getLine() + " col " + this.getRight().getCol());
        }
        if (this.getLeft() instanceof ColumnName) {
            ColumnName left = (ColumnName) this.getLeft();
            left.validate(data);
            if (data.get(left.getName()) != "Num") {
                throw new ValidateException("Expression requires 2 numeric columns, found '" + left.getName() + "' on line " + left.getLine() + " col " + left.getCol());
            }
        }
        if (this.getRight() instanceof ColumnName) {
            ColumnName right = (ColumnName) this.getRight();
            right.validate(data);
            if (data.get(right.getName()) != "Num") {
                throw new ValidateException("Expression requires 2 numeric columns, found '" + right.getName() + "' on line " + right.getLine() + " col " + right.getCol());
            }
        }
        if (this.getLeft() instanceof ArithmeticExpr) {
            (this.getLeft()).validate(data);
        }
        if (this.getRight() instanceof ArithmeticExpr) {
            (this.getRight()).validate(data);
        }

    }
}
