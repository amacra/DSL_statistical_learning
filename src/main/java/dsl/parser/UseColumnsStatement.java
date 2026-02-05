package dsl.parser;

import java.util.List;

public class UseColumnsStatement extends Statement {
    private final List<ColumnName> names;
    
    public UseColumnsStatement(List<ColumnName> names, int line, int col) {
        super(line, col);
        this.names = names;
    }
    
    public List<ColumnName> getNames() {
        return names;
    }
}
