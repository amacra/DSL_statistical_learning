package dsl.parser;

import java.util.List;
import dsl.Token;

public class FunctionDefinition extends Statement {
    private final Token defineToken;
    private final Token name;
    private final Token leftParen;
    private final List<Parameter> parameters;
    private final Token rightParen;
    private final Token colonToken;
    private final Block body;
    
    public FunctionDefinition(Token defineToken, Token name, Token leftParen, 
                              List<Parameter> parameters, Token rightParen, 
                              Token colonToken, Block body, int line, int col) {
        super(line, col);
        this.defineToken = defineToken;
        this.name = name;
        this.leftParen = leftParen;
        this.parameters = parameters;
        this.rightParen = rightParen;
        this.colonToken = colonToken;
        this.body = body;
    }
    
    public Token getDefineToken() {
        return defineToken;
    }
    
    public Token getName() {
        return name;
    }
    
    public Token getLeftParen() {
        return leftParen;
    }
    
    public List<Parameter> getParameters() {
        return parameters;
    }
    
    public Token getRightParen() {
        return rightParen;
    }
    
    public Token getColonToken() {
        return colonToken;
    }
    
    public Block getBody() {
        return body;
    }
}
