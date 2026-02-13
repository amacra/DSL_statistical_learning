package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class NewColumnStatement extends Statement {
    private final Expression name;
    private final Expression expr;
    
    public NewColumnStatement(Expression name, Expression expr, int line, int col) {
        super(line, col);
        this.name = name;
        this.expr = expr;
    }
    
    public Expression getName() {
        return name;
    }
    
    public Expression getExpr() {
        return expr;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        expr.validate(data);
        if (name instanceof ColumnName) {
            if (data.containsKey(((ColumnName) name).getName())) {
                throw new ValidateException("New name '" + ((ColumnName) name).getName() + "' is already an existing column's name, line " + name.getLine() + " col " + name.getCol());
            }
        }

    }

    public Map<String, String> addCol(Map<String, String> data) {
        if (name instanceof ColumnName) {
            if ((expr instanceof ArithmeticExpr) || (expr instanceof NumberLiteral)) {
                data.put(((ColumnName) name).getName(), "Num");
            } else if (expr instanceof ComparisonExpr) {
                if ((((ComparisonExpr) expr).getOp() == CompOperator.LESS_THAN) || (((ComparisonExpr) expr).getOp() == CompOperator.LESS_EQUAL) || (((ComparisonExpr) expr).getOp() == CompOperator.GREATER_THAN) || (((ComparisonExpr) expr).getOp() == CompOperator.GREATER_EQUAL)) {
                    data.put(((ColumnName) name).getName(), "Num");
                } else {
                    if ((((ComparisonExpr) expr).getLeft() instanceof NumberLiteral) || (((ComparisonExpr) expr).getRight() instanceof NumberLiteral) || (((ComparisonExpr) expr).getLeft() instanceof MeanExpr) || (((ComparisonExpr) expr).getRight() instanceof MeanExpr) || (((ComparisonExpr) expr).getLeft() instanceof MedianExpr) || (((ComparisonExpr) expr).getRight() instanceof MedianExpr) || (((ComparisonExpr) expr).getLeft() instanceof SdExpr) || (((ComparisonExpr) expr).getRight() instanceof SdExpr)) {
                        data.put(((ColumnName) name).getName(), "Num");
                    } else if ((((ComparisonExpr) expr).getLeft() instanceof StringLiteral) || (((ComparisonExpr) expr).getRight() instanceof StringLiteral)) {
                        data.put(((ColumnName) name).getName(), "Text");
                    } else {
                        if ((((ComparisonExpr) expr).getLeft() instanceof ColumnName)) {
                            data.put(((ColumnName) name).getName(), data.get(((ColumnName) ((ComparisonExpr) expr).getLeft()).getName()));
                        } else {
                            data.put(((ColumnName) name).getName(), data.get(((ColumnName) ((ComparisonExpr) expr).getRight()).getName()));
                        }
                    }
                }

            } else {
                data.put(((ColumnName) name).getName(), "Text");
            }
        }
        return data;
    }
}
