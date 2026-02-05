package dsl.parser;

public class ColumnLiteral extends Literal {
    private final String name;
    
    public ColumnLiteral(String name, int line, int col) {
        super(line, col);
        this.name = name;
    }
    
    public String getName() {
        return name;
    }
}
