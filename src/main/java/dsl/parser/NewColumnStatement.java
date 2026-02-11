package dsl.parser;

import dsl.ValidateException;

import java.util.Map;

public class NewColumnStatement extends Statement {
    private final Expression name;
    private final Expression expr;
    
    public NewColumnStatement(Expression name, Expression expr, int line, int col) {
        super(line, col);
        this.name = name;
        this.expr = expr;
    }
    
    public Expression getName() {
        return name;
    }
    
    public Expression getExpr() {
        return expr;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        expr.validate(data);
        if (name instanceof ColumnName) {
            if (data.containsKey(((ColumnName) name).getName())) {
                throw new ValidateException("New name '" + ((ColumnName) name).getName() + "' is already an existing column's name, line " + name.getLine() + " col " + name.getCol());
            }
        }

    }
}
