package dsl.parser;

import dsl.Token;

public class Parameter extends Node {
    private final Token name;
    private final String stringName;
    private final Token colonToken;
    private final Token type;
    private final ParamType paramType;

    public ParamType setParamType(String n) {
        if (n.equals("column")) {
            return ParamType.COLUMN;
        } else if (n.equals("number")) {
            return ParamType.NUMBER;
        } else if (n.equals("text")) {
            return ParamType.TEXT;
        } else {
            return ParamType.BOOLEAN;
        }
    }
    
    public Parameter(Token name, Token colonToken, Token type, int line, int col) {
        super(line, col);
        this.name = name;
        this.stringName = name.getOriginalString();
        this.colonToken = colonToken;
        this.type = type;
        this.paramType = setParamType(type.getOriginalString());
    }

    public Parameter(String stringName, ParamType paramType, int line, int col) {
        super(line, col);
        this.name = null;
        this.stringName = stringName;
        this.colonToken = null;
        this.type = null;
        this.paramType = paramType;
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

    public String getStringName() {
        return stringName;
    }

    public ParamType getParamType() {
        return paramType;
    }
}
