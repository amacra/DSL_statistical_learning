package dsl.parser;

public class StringLiteral extends Literal {
    private final String string;
    
    public StringLiteral(String string, int line, int col) {
        super(line, col);
        this.string = string;
    }
    
    public String getString() {
        return string;
    }
}
