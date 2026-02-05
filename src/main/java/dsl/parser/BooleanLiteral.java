package dsl.parser;

public class BooleanLiteral extends Literal {
    private final boolean value;
    
    public BooleanLiteral(boolean value, int line, int col) {
        super(line, col);
        this.value = value;
    }
    
    public boolean getValue() {
        return value;
    }
}
