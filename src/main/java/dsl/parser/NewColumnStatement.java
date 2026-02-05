package dsl.parser;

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
}
