package dsl.parser;

import java.util.List;

public class DropColumnsStatement extends Statement {
    private final List<ColumnName> names;
    
    public DropColumnsStatement(List<ColumnName> names, int line, int col) {
        super(line, col);
        this.names = names;
    }
    
    public List<ColumnName> getNames() {
        return names;
    }
}
