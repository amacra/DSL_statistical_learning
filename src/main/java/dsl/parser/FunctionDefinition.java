package dsl.parser;

import dsl.Token;
import dsl.ValidateException;

import java.util.List;
import java.util.Map;

public class FunctionDefinition extends Statement {
    private final Token defineToken;
    private final Token name;
    private final String stringName;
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
        this.stringName = name.getOriginalString();
        this.leftParen = leftParen;
        this.parameters = parameters;
        this.rightParen = rightParen;
        this.colonToken = colonToken;
        this.body = body;
    }

    public FunctionDefinition(String stringName,
                              List<Parameter> parameters, Block body, int line, int col) {
        super(line, col);
        this.defineToken = null;
        this.name = null;
        this.stringName = stringName;
        this.leftParen = null;
        this.parameters = parameters;
        this.rightParen = null;
        this.colonToken = null;
        this.body = body;
    }
    
    public Token getDefineToken() {
        return defineToken;
    }
    
    public Token getName() {
        return name;
    }

    public String getStringName() {
        return stringName;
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

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        if (body != null) {
            body.validate(data);
        }


    }
}
