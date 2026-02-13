package dsl.parser;

import dsl.ValidateException;

import java.util.List;
import java.util.Map;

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

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        if (!all) {
            if (oldNames.size() != newNames.size()) {
                throw new ValidateException("The number of columns to rename does not match the number of provided new names, line " + this.getLine() + " col " + this.getCol());
            }
            for (ColumnName cn : oldNames) {
                cn.validate(data);
            }

        } else {
            if (newNames.size() != data.size()) {
                throw new ValidateException("List of new names must have the same number of elements as number of columns, line " + this.getLine() + " col " + this.getCol());
            }
        }

        for (ColumnName cn : newNames) {
            if (data.containsKey(cn.getName())) {
                throw new ValidateException("New name '" + cn.getName() + "' is already an existing column's name, line " + cn.getLine() + " col " + cn.getCol());
            }
        }

    }

    public Map<String, String> renameCol(Map<String, String> data) {
        if (!all) {
            for (int i = 0; i < oldNames.size(); i++) {
                data.put(newNames.get(i).getName(), data.get(oldNames.get(i).getName()));
                data.remove(oldNames.get(i).getName());
            }
        } else {
            List<Map.Entry<String, String>> vals = data.entrySet().stream().toList();
            for (int i = 0; i < newNames.size(); i++) {
                data.put(newNames.get(i).getName(), vals.get(i).getValue());
                data.remove(vals.get(i).getKey());
            }


        }

        return data;
    }
}
