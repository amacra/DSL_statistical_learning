package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class OutputStatement extends Statement {
    private final Expression out;
    
    public OutputStatement(Expression out, int line, int col) {
        super(line, col);
        this.out = out;
    }
    
    public Expression getOut() {
        return out;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        out.validate(data);

    }
}
