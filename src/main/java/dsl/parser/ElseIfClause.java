package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

//comparisonExpr must be ComparisonExpr, BooleanLiteral, or LogicalExpr where the subexpressions are also these 3 options.
public class ElseIfClause extends Node {
    private final Expression comparisonExpr;
    private final Block then;
    
    public ElseIfClause(Expression comparisonExpr, Block then, int line, int col) {
        super(line, col);
        this.comparisonExpr = comparisonExpr;
        this.then = then;
    }
    
    public Expression getComparisonExpr() {
        return comparisonExpr;
    }
    
    public Block getThen() {
        return then;
    }

    public void validate(Map<String, String> data) throws ValidateException {
        if (!((comparisonExpr instanceof ComparisonExpr) || (comparisonExpr instanceof LogicalExpr) || (comparisonExpr instanceof BooleanLiteral) ||(comparisonExpr instanceof ParameterReference))) {
            throw new ValidateException("Invalid If condition, line " + comparisonExpr.getLine() + " col " + comparisonExpr.getCol());
        }
        comparisonExpr.validate(data);
        if (then != null) {
            then.validate(data);
        }


    }
}
