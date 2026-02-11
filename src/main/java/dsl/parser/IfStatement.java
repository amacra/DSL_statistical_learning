package dsl.parser;

import dsl.Token;
import dsl.ValidateException;

import java.util.List;
import java.util.Map;

//condition must be ComparisonExpr, BooleanLiteral, or LogicalExpr where the subexpressions are also these 3 options.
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

    public IfStatement(Expression condition, Block thenBlock,
                       List<ElseIfClause> elseIfClauses,
                       Block otherwiseBlock, int line, int col) {
        super(line, col);
        this.ifToken = null;
        this.condition = condition;
        this.thenBlock = thenBlock;
        this.elseIfClauses = elseIfClauses;
        this.otherwiseToken = null;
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

    @Override
    public void validate(Map<String, String> data) throws ValidateException {
        if (!((condition instanceof ComparisonExpr) || (condition instanceof LogicalExpr) || (condition instanceof BooleanLiteral) || (condition instanceof ParameterReference))) {
            throw new ValidateException("Invalid If condition, line " + condition.getLine() + " col " + condition.getCol());
        }
        condition.validate(data);
        if (thenBlock != null) {
            thenBlock.validate(data);
        }

        for (ElseIfClause e : elseIfClauses) {
            e.validate(data);
        }
        if (otherwiseBlock != null) {
            otherwiseBlock.validate(data);
        }


    }
}
