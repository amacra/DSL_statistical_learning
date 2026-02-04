package dsl.parser;

public class Argument extends Node {
    private final String name;
    private final Literal value;
    
    public Argument(String name, Literal value, int line, int col) {
        super(line, col);
        this.name = name;
        this.value = value;
    }
    
    public String getName() {
        return name;
    }
    
    public Literal getValue() {
        return value;
    }
}
