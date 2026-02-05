package dsl.parser;

public abstract class Operation extends Expression {
    private final Expression left;
    private final Expression right;
    
    public Operation(Expression left, Expression right, int line, int col) {
        super(line, col);
        this.left = left;
        this.right = right;
    }
    
    public Expression getLeft() {
        return left;
    }
    
    public Expression getRight() {
        return right;
    }
}
