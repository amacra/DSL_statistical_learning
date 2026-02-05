package dsl.parser;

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
}
