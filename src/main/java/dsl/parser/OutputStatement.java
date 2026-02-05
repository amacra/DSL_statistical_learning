package dsl.parser;

public class OutputStatement extends Statement {
    private final Expression out;
    
    public OutputStatement(Expression out, int line, int col) {
        super(line, col);
        this.out = out;
    }
    
    public Expression getOut() {
        return out;
    }
}
