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