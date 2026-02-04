package dsl.parser;

public class CountRowsExpr extends Statistics {
    private final Expression cond;
    
    public CountRowsExpr(Expression cond, int line, int col) {
        super(line, col);
        this.cond = cond;
    }
    
    public Expression getCond() {
        return cond;
    }
}
