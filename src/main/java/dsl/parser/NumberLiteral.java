package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class NumberLiteral extends Literal {
    private final float num;
    
    public NumberLiteral(float num, int line, int col) {
        super(line, col);
        this.num = num;
    }
    
    public float getNum() {
        return num;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {

    }
}
