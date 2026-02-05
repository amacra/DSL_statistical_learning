package dsl.parser;

public class NumberLiteral extends Literal {
    private final float num;
    
    public NumberLiteral(float num, int line, int col) {
        super(line, col);
        this.num = num;
    }
    
    public float getNum() {
        return num;
    }
}
