package dsl.parser;

import java.util.List;
import dsl.Token;

public class IfStatement extends Statement {
    private final Token ifToken;
    private final Expression condition;
    private final Block thenBlock;
    private final List<ElseIfClause> elseIfClauses;
    private final Token otherwiseToken;
    private final Block otherwiseBlock;
    
    public IfStatement(Token ifToken, Expression condition, Block thenBlock, 
                      List<ElseIfClause> elseIfClauses, Token otherwiseToken, 
                      Block otherwiseBlock, int line, int col) {
        super(line, col);
        this.ifToken = ifToken;
        this.condition = condition;
        this.thenBlock = thenBlock;
        this.elseIfClauses = elseIfClauses;
        this.otherwiseToken = otherwiseToken;
        this.otherwiseBlock = otherwiseBlock;
    }
    
    public Token getIfToken() {
        return ifToken;
    }
    
    public Expression getCondition() {
        return condition;
    }
    
    public Block getThenBlock() {
        return thenBlock;
    }
    
    public List<ElseIfClause> getElseIfClauses() {
        return elseIfClauses;
    }
    
    public Token getOtherwiseToken() {
        return otherwiseToken;
    }
    
    public Block getOtherwiseBlock() {
        return otherwiseBlock;
    }
}
