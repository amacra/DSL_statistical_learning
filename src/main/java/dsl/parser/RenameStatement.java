package dsl.parser;

import java.util.List;

public class RenameStatement extends Statement {
    // all represents whether the user wants to rename all columns. If true, oldNames and newNames are irrelevant
    private final boolean all;
    private final List<ColumnName> oldNames;
    private final List<ColumnName> newNames;
    
    public RenameStatement(boolean all, List<ColumnName> oldNames, List<ColumnName> newNames, int line, int col) {
        super(line, col);
        this.all = all;
        this.oldNames = oldNames;
        this.newNames = newNames;
    }
    
    public boolean isAll() {
        return all;
    }
    
    public List<ColumnName> getOldNames() {
        return oldNames;
    }
    
    public List<ColumnName> getNewNames() {
        return newNames;
    }
}
