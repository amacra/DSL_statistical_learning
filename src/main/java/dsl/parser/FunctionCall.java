package dsl.parser;

import dsl.ValidateException;

import java.util.List;
import java.util.Map;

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

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        if (statements != null) {
            statements.validate(data);
        }


    }
}
