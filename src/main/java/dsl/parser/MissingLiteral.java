package dsl.parser;

import dsl.Token;
import dsl.ValidateException;

import java.util.Map;

public class MissingLiteral extends Literal {
    private final Token token;
    
    public MissingLiteral(Token token, int line, int col) {
        super(line, col);
        this.token = token;
    }

    public MissingLiteral(int line, int col) {
        super(line, col);
        this.token = null;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {

    }

    public Token getToken() {
        return token;
    }
}
