package dsl.parser;

import dsl.ValidateException;

import java.util.List;
import java.util.Map;

public class SortStatement extends Statement {
    private final List<SortSpec> sortSpecs;
    
    public SortStatement(List<SortSpec> sortSpecs, int line, int col) {
        super(line, col);
        this.sortSpecs = sortSpecs;
    }
    
    public List<SortSpec> getSortSpecs() {
        return sortSpecs;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        for (SortSpec s : sortSpecs) {
            s.validate(data);
        }

    }
}
