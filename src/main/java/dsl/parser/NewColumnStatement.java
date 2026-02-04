package dsl.parser;

public class NewColumnStatement extends Statement {
    private final ColumnName name;
    private final Expression expr;
    
    public NewColumnStatement(ColumnName name, Expression expr, int line, int col) {
        super(line, col);
        this.name = name;
        this.expr = expr;
    }
    
    public ColumnName getName() {
        return name;
    }
    
    public Expression getExpr() {
        return expr;
    }
}
