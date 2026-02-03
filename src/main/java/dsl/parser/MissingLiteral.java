package dsl.parser;

import dsl.Token;

public class MissingLiteral extends Expression {
    private final Token token;
    
    public MissingLiteral(Token token, int line, int col) {
        super(line, col);
        this.token = token;
    }
    
    public Token getToken() {
        return token;
    }
}
