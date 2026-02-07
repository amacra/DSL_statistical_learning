package dsl.parser;

import dsl.Token;

public class ParameterReference extends Expression {
    private final String name;
    private final Token token;
    
    public ParameterReference(String name, Token token, int line, int col) {
        super(line, col);
        this.name = name;
        this.token = token;
    }

    public ParameterReference(String name, int line, int col) {
        super(line, col);
        this.name = name;
        this.token = null;
    }
    
    public String getName() {
        return name;
    }
    
    public Token getToken() {
        return token;
    }
}
