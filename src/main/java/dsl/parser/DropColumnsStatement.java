package dsl.parser;

import dsl.ValidateException;

import java.util.List;
import java.util.Map;

public class DropColumnsStatement extends Statement {
    private final List<ColumnName> names;
    
    public DropColumnsStatement(List<ColumnName> names, int line, int col) {
        super(line, col);
        this.names = names;
    }
    
    public List<ColumnName> getNames() {
        return names;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        for (ColumnName cn : names) {
            cn.validate(data);
        }
    }

    public Map<String, String> dropCol(Map<String, String> data) {
        for (ColumnName cn : names) {
            data.remove(cn.getName());
        }
        return data;
    }
}
