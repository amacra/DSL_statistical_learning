package dsl.parser;

import dsl.Token;
import dsl.ValidateException;

import java.util.Map;

public class MeanExpr extends Statistics {
    private final Token meanToken;
    private final Token ofToken;
    private final ColumnName column;
    
    public MeanExpr(Token meanToken, Token ofToken, ColumnName column, int line, int col) {
        super(line, col);
        this.meanToken = meanToken;
        this.ofToken = ofToken;
        this.column = column;
    }

    public MeanExpr(ColumnName column, int line, int col) {
        super(line, col);
        this.meanToken = null;
        this.ofToken = null;
        this.column = column;
    }
    
    public Token getMeanToken() {
        return meanToken;
    }
    
    public Token getOfToken() {
        return ofToken;
    }
    
    public ColumnName getColumn() {
        return column;
    }

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        column.validate(data);
        if(data.get(column.getName()) != "Num") {
            throw new ValidateException("Can only find mean of numeric columns, found '" + column.getName() + "' on line " + column.getLine() + " col " + column.getCol());
        }

    }
}
