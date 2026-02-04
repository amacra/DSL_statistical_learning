package dsl;

public class Token {
    private final TokenType type;
    private final String originalString;
    private final Object literal;
    private final int line;
    private final int column;
    
    public Token(TokenType type, String originalString, Object literal, int line, int column) {
        this.type = type;
        this.originalString = originalString;
        this.literal = literal;

        // why we need these: 
        // Error at line 2, column 12: blahblahblah
        this.line = line; // so we can tell the user where the error is
        this.column = column; // so we can tell the user where the error is
    }
    
    public TokenType getType() {
        return type;
    }
    
    public String getOriginalString() {
        return originalString;
    }
    
    public Object getLiteral() {
        return literal;
    }
    
    public int getLine() {
        return line;
    }
    
    public int getColumn() {
        return column;
    }
    
    @Override
    public String toString() {
        return String.format("Token(%s, \"%s\", %s, %d, %d)", 
            type, 
            originalString != null ? originalString.replace("\"", "\\\"") : "", 
            literal != null ? literal.toString() : "null", 
            line, 
            column);
    }
}