package dsl.parser;

import dsl.Token;
import dsl.TokenType;
import dsl.ValidateException;

import java.util.Map;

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

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        (this.getLeft()).validate(data);
        (this.getRight()).validate(data);
        if ((this.getLeft() instanceof ColumnName) && (this.getRight() instanceof ColumnName)) {
            ColumnName left = (ColumnName) this.getLeft();
            ColumnName right = (ColumnName) this.getRight();
            if (left.getName() == right.getName()) {
                throw new ValidateException("The two columns to compare cannot be the same, line " + left.getLine() + " col " + left.getCol());
            }
            if (data.get(left.getName()) != data.get(right.getName())) {
                throw new ValidateException("Comparing two columns requires columns of the same type, line " + left.getLine() + " col " + left.getCol());
            } else if (data.get(left.getName()) == "Text") {
                if (!((op == CompOperator.EQUALS) || (op == CompOperator.NOT_EQUALS))) {
                    throw new ValidateException("Comparing Text columns requires either = or != operator, line " + this.getLine() + " col " + this.getCol());
                }
            }
        } else if ((this.getLeft() instanceof ColumnName) && (this.getRight() instanceof Literal)) {
            ColumnName left = (ColumnName) this.getLeft();
            if (this.getRight() instanceof NumberLiteral) {
                if (data.get(left.getName()) != "Num") {
                    throw new ValidateException("Comparing a column to a number requires a numeric column, found '" + left.getName() + "', line " + left.getLine() + " col " + left.getCol());
                }
            } else if (this.getRight() instanceof StringLiteral) {
                if (data.get(left.getName()) != "Text") {
                    throw new ValidateException("Comparing a column to a string requires a non-numeric column, found '" + left.getName() + "', line " + left.getLine() + " col " + left.getCol());
                }
                if (!((op == CompOperator.EQUALS) || (op == CompOperator.NOT_EQUALS))) {
                    throw new ValidateException("Comparing a column to a string requires either = or != operator, line " + this.getLine() + " col " + this.getCol());
                }
            } else if (!(this.getRight() instanceof MissingLiteral)) {
                throw new ValidateException("Incompatible comparison type, line " + (this.getRight()).getLine() + " col " + (this.getRight()).getCol());
            }
        } else if ((this.getLeft() instanceof ColumnName) && ((this.getRight() instanceof MeanExpr) || (this.getRight() instanceof MedianExpr) || (this.getRight() instanceof ModeExpr) || (this.getRight() instanceof SdExpr))) {
            ColumnName left = (ColumnName) this.getLeft();
            if (!(this.getRight() instanceof ModeExpr)) {
                if (data.get(left.getName()) != "Num") {
                    throw new ValidateException("Comparing a column to a mean, median, sd requires a numeric column, found '" + left.getName() + "', line " + left.getLine() + " col " + left.getCol());
                }
            } else {
                ColumnName c = ((ModeExpr) this.getRight()).getColumn();
                if (data.get(left.getName()) != data.get(c.getName())) {
                    throw new ValidateException("Comparing a column to a mode expression requires columns of the same type, line " + left.getLine() + " col " + left.getCol());
                }
            }

        } else if ((this.getRight() instanceof ColumnName) && (this.getLeft() instanceof Literal)) {
            ColumnName right = (ColumnName) this.getRight();
            if (this.getLeft() instanceof NumberLiteral) {
                if (data.get(right.getName()) != "Num") {
                    throw new ValidateException("Comparing a column to a number requires a numeric column, found '" + right.getName() + "', line " + right.getLine() + " col " + right.getCol());
                }
            } else if (this.getLeft() instanceof StringLiteral) {
                if (data.get(right.getName()) != "Text") {
                    throw new ValidateException("Comparing a column to a string requires a non-numeric column, found '" + right.getName() + "', line " + right.getLine() + " col " + right.getCol());
                }
                if (!((op == CompOperator.EQUALS) || (op == CompOperator.NOT_EQUALS))) {
                    throw new ValidateException("Comparing a column to a string requires either = or != operator, line " + this.getLine() + " col " + this.getCol());
                }
            } else if (!(this.getLeft() instanceof MissingLiteral)) {
                throw new ValidateException("Incompatible comparison type, line " + (this.getRight()).getLine() + " col " + (this.getRight()).getCol());
            }
        } else if ((this.getRight() instanceof ColumnName) && ((this.getLeft() instanceof MeanExpr) || (this.getLeft() instanceof MedianExpr) || (this.getLeft() instanceof ModeExpr) || (this.getLeft() instanceof SdExpr))) {
            ColumnName right = (ColumnName) this.getRight();
            if (!(this.getLeft() instanceof ModeExpr)) {
                if (data.get(right.getName()) != "Num") {
                    throw new ValidateException("Comparing a column to a mean, median, sd requires a numeric column, found '" + right.getName() + "', line " + right.getLine() + " col " + right.getCol());
                }
            } else {
                ColumnName c = ((ModeExpr) this.getLeft()).getColumn();
                if (data.get(right.getName()) != data.get(c.getName())) {
                    throw new ValidateException("Comparing a column to a mode expression requires columns of the same type, line " + right.getLine() + " col " + right.getCol());
                }
            }

        } else if (!(bothNumeric() || bothStrings() || bothBooleans() || hasPlaceholderOrParam() || countRowsOrColumnsVsNumber() || aggregateVsNumber())) {
            throw new ValidateException("Incompatible types in comparison expression, line " + this.getLine() + " col " + this.getCol());
        } else if ((this.getLeft() instanceof StringLiteral) && (this.getRight() instanceof StringLiteral)) {
            if (!((op == CompOperator.EQUALS) || (op == CompOperator.NOT_EQUALS))) {
                throw new ValidateException("Comparing two strings requires either = or != operator, line " + this.getLine() + " col " + this.getCol());
            }
        }
    }

    // START code generated by composer 1 Feb 21, 2026
    private boolean bothNumeric() {
        return getLeft() instanceof NumberLiteral && getRight() instanceof NumberLiteral;
    }

    private boolean bothStrings() {
        return getLeft() instanceof StringLiteral && getRight() instanceof StringLiteral;
    }

    private boolean bothBooleans() {
        return getLeft() instanceof BooleanLiteral && getRight() instanceof BooleanLiteral;
    }

    private boolean hasPlaceholderOrParam() {
        return getLeft() instanceof ParameterReference || getRight() instanceof ParameterReference
                || getRight() instanceof PlaceholderExpression;
    }

    private boolean countRowsOrColumnsVsNumber() {
        boolean leftIsCount = getLeft() instanceof CountRowsExpr || getLeft() instanceof CountColumnsExpr;
        boolean rightIsCount = getRight() instanceof CountRowsExpr || getRight() instanceof CountColumnsExpr;
        boolean otherIsNum = getLeft() instanceof NumberLiteral || getRight() instanceof NumberLiteral;
        return (leftIsCount || rightIsCount) && otherIsNum;
    }

    private boolean aggregateVsNumber() {
        boolean leftIsAggregate = getLeft() instanceof MeanExpr || getLeft() instanceof MedianExpr || getLeft() instanceof SdExpr;
        boolean rightIsAggregate = getRight() instanceof MeanExpr || getRight() instanceof MedianExpr || getRight() instanceof SdExpr;
        boolean otherIsNum = getLeft() instanceof NumberLiteral || getRight() instanceof NumberLiteral;
        return (leftIsAggregate || rightIsAggregate) && otherIsNum;
    }
     // END code generated by composer 1 Feb 21, 2026
}
