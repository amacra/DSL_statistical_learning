package dsl.parser;

import dsl.Token;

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
    
    public Token getToken() {
        return token;
    }
}
