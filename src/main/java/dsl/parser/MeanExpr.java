package dsl.parser;

import dsl.Token;

public class MeanExpr extends Expression {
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
}
