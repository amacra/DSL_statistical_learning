## The Parse will output a ParseTree:
## i swear i will b done some time tomorrow there's a lot of things to define ;-;

```java
package dsl;

import java.util.List;

public class ParseTree {
    private final List<StatementNode> statements;
    
    public ParseTree(List<StatementNode> statements) {
        this.statements = statements;
    }
    
    public List<StatementNode> getStatements() {
        return statements;
    }
}
```


Parser catches syntax errors (missing colon, bad keywords), while AST Converter catches semantic errors (undefined function, type mismatch, load not first).

## Statement Nodes
Everything in the tree is a statement node. Some Statement nodes (leaves) have no children. Other types of statement nodes will have children. Every statement node has a line and a column number for error messaging so we can do something like: 

"Error on line 2 column 16: ...."

```java
package dsl;

public abstract class StatementNode {
    protected final int line;
    protected final int column;
    
    public StatementNode(int line, int column) {
        this.line = line;
        this.column = column;
    }
    
    public int getLine() {
        return line;
    }
    
    public int getColumn() {
        return column;
    }
}
```

---

Then each concrete statement extends `StatementNode`. For example:
Load statement has no children. 

```java
package dsl;

public class LoadStatementNode extends StatementNode {
    private final String path;
    
    public LoadStatementNode(String path, int line, int column) {
        super(line, column);
        this.path = path;
    }
    
    public String getPath() {
        return path;
    }
}
```

Use-column needs a list of columns. 

DSL: 
```bash
use columns 'Region', 'Revenue'
```

```java
package dsl;

import java.util.List;

public class UseColumnsNode extends StatementNode {
    private final List<String> columnNames;
    
    public UseColumnsNode(List<String> columnNames, int line, int column) {
        super(line, column);
        this.columnNames = columnNames;
    }
    
    public List<String> getColumnNames() {
        return columnNames;
    }
}
```


The If-block needs a list of children who are the ElseIf blocks.

Node: Nested ifs work because BlockNode contains a List<StatementNode>, and IfStatementNode is a StatementNode. So you just put an IfStatementNode inside another's block.

```java
package dsl;

import java.util.List;

public class BlockNode {
    private final List<StatementNode> statements;  // Can contain ANY statement type
    
    public BlockNode(List<StatementNode> statements) {
        this.statements = statements;
    }
    
    public List<StatementNode> getStatements() {
        return statements;
    }
}

public class IfStatementNode extends StatementNode {
    private final ConditionNode condition;
    private final BlockNode thenBlock;
    private final List<ElseIfClause> elseIfClauses;
    private final BlockNode otherwiseBlock;  // nullable
    
    public IfStatementNode(ConditionNode condition, BlockNode thenBlock,
                           List<ElseIfClause> elseIfClauses, BlockNode otherwiseBlock,
                           int line, int column) {
        super(line, column);
        this.condition = condition;
        this.thenBlock = thenBlock;
        this.elseIfClauses = elseIfClauses;
        this.otherwiseBlock = otherwiseBlock;
    }
    
    public ConditionNode getCondition() { return condition; }
    public BlockNode getThenBlock() { return thenBlock; }
    public List<ElseIfClause> getElseIfClauses() { return elseIfClauses; }
    public BlockNode getOtherwiseBlock() { return otherwiseBlock; }
}
```

---

## Parser Error Example

The parser catches syntax errors and reports them with line and column numbers. Here's an example:

**Bad syntax (missing colon after if condition):**
```bash
load "data.csv"
if 'Revenue' > 1000
    output summary
```

**Error message:**
```
Error on line 2 column 21: Expected ':' after condition, found newline
```

### How the Parser Catches This Error

The parser uses a `Token` class that tracks position:

```java
package dsl;

public class Token {
    private final TokenType type;
    private final String value;
    private final int line;
    private final int column;
    
    public Token(TokenType type, String value, int line, int column) {
        this.type = type;
        this.value = value;
        this.line = line;
        this.column = column;
    }
    
    public TokenType getType() { return type; }
    public String getValue() { return value; }
    public int getLine() { return line; }
    public int getColumn() { return column; }
}
```

The parser method for if-statements checks for the required colon:

```java
package dsl;

public class Parser {
    private List<Token> tokens;
    private int current = 0;
    
    private IfStatementNode parseIfStatement() {
        Token ifToken = consume(TokenType.IF);  // saves line/column
        ConditionNode condition = parseCondition();
        
        // This is where the error is caught
        if (!check(TokenType.COLON)) {
            Token badToken = peek();  // the token where we expected ':'
            throw new ParseException(
                "Expected ':' after condition, found " + badToken.getValue(),
                badToken.getLine(),
                badToken.getColumn()
            );
        }
        consume(TokenType.COLON);
        
        BlockNode thenBlock = parseBlock();
        List<ElseIfClause> elseIfClauses = parseElseIfClauses();
        BlockNode otherwiseBlock = parseOtherwiseBlock();  // may be null
        
        return new IfStatementNode(condition, thenBlock, elseIfClauses, 
                                   otherwiseBlock, ifToken.getLine(), ifToken.getColumn());
    }
    
    private Token peek() {
        return tokens.get(current);
    }
    
    private boolean check(TokenType type) {
        return peek().getType() == type;
    }
    
    private Token consume(TokenType type) {
        if (check(type)) {
            return tokens.get(current++);
        }
        Token badToken = peek();
        throw new ParseException(
            "Expected " + type + ", found " + badToken.getValue(),
            badToken.getLine(),
            badToken.getColumn()
        );
    }
}
```

The `ParseException` formats the error message:

```java
package dsl;

public class ParseException extends RuntimeException {
    public ParseException(String message, int line, int column) {
        super("Error on line " + line + " column " + column + ": " + message);
    }
}
```