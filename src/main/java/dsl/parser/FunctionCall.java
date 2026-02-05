package dsl.parser;

import java.util.List;

public class FunctionCall extends Statement {
    private final String name;
    private final List<Argument> arguments;
    private final Block statements;
    
    public FunctionCall(String name, List<Argument> arguments, Block statements, int line, int col) {
        super(line, col);
        this.name = name;
        this.arguments = arguments;
        this.statements = statements;
    }
    
    public String getName() {
        return name;
    }
    
    public List<Argument> getArguments() {
        return arguments;
    }
    
    public Block getStatements() {
        return statements;
    }
}
