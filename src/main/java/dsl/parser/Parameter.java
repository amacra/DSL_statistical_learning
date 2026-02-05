package dsl.parser;

import dsl.Token;

public class Parameter extends Node {
    private final Token name;
    private final Token colonToken;
    private final Token type;
    
    public Parameter(Token name, Token colonToken, Token type, int line, int col) {
        super(line, col);
        this.name = name;
        this.colonToken = colonToken;
        this.type = type;
    }
    
    public Token getName() {
        return name;
    }
    
    public Token getColonToken() {
        return colonToken;
    }
    
    public Token getType() {
        return type;
    }
}
