package dsl.parser;

import java.util.List;

public class SortStatement extends Statement {
    private final List<SortSpec> sortSpecs;
    
    public SortStatement(List<SortSpec> sortSpecs, int line, int col) {
        super(line, col);
        this.sortSpecs = sortSpecs;
    }
    
    public List<SortSpec> getSortSpecs() {
        return sortSpecs;
    }
}
