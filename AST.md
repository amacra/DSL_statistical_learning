# AST Definitions

This document defines all node types needed to represent the synax of the DSL. Each node definition includes:
1. Rough Classes and Hierarchy
2. Examples with the input syntax tree and the output AST
3. Summary of Node Types

---

## Table of Contents

1. [AST Def](#ast-def)
2. [Root Node](#root-node)
3. [Statement Nodes](#statement-nodes)
4. [Control Flow Nodes](#control-flow-nodes)
5. [Node Summary](#node-type-summary)

---
## AST Def
ALL FIELDS ARE PRIVATE FINAL
### Node

```java
public abstract class Node {
    private final int line;
    private final int col;
    
    public Node(int line, int col){
        this.line = line;
        this.col = col;
    }
}
```

### Program

```java
public class Program extends Node {
    private final List<Statement> statements;
    
    public Program(List<Statement> statements, int line, int col){
        this.statements = statements;
        super(line, col);
    }
}
```

### Statement

```java
public abstract class Statement extends Node {
    public Statement(int line, int col) {
        super(line, col);
    }
    
}
```

### LoadStatement

```java
public class LoadStatement extends Statement {
    StringLiteral path;
    
    public LoadStatement(StringLiteral path, int line, int col) {
        this.path = path;
        super(line, col);
    }
    
}
```

### UseColumnsStatement

```java
public class UseColumnsStatement extends Statement {
    List<ColumnName> names;
    
    public UseColumnsStatement(List<ColumnName> names, int line, int col) {
        this.names = names;
        super(line, col);
    }
    
}
```

### DropColumnsStatement

```java
public class DropColumnsStatement extends Statement {
    List<ColumnName> names;
    
    public DropColumnsStatement(List<ColumnName> names, int line, int col) {
        this.names = names;
        super(line, col);
    }
    
}
```

### KeepRowsStatement

```java
//condition must be ComparisonExpr, BooleanLiteral, or LogicalExpr where the subexpressions are also these 3 options.
public class KeepRowsStatement extends Statement {
    Expression condition;
    
    public KeepRowsStatement(Expression condition, int line, int col) {
        this.condition = condition;
        super(line, col);
    }
    
}
```

### DropRowsStatement
```java
//condition must be ComparisonExpr, BooleanLiteral, or LogicalExpr where the subexpressions are also these 3 options.
public class DropRowsStatement extends Statement {
    Expression condition;
    
    public DropRowsStatement(Expression condition, int line, int col) {
        this.condition = condition;
        super(line, col);
    }
    
}
```

### NewColumnStatement
```java
public class NewColumnStatement extends Statement {
    Expression name;
    Expression expr;
    
    public NewColumnStatement(Expression name, Expression expr, int line, int col) {
        this.name = name;
        this.expr = expr;
        super(line, col);
    }
    
}
```

### RenameStatement
```java
//all represents whether the user wants to rename all columns. If true, oldNames and newNames are irrelevant
public class RenameStatement extends Statement {
    boolean all;
    List<ColumnName> oldNames;
    List<ColumnName> newNames;
    
    public RenameStatement(boolean all, List<ColumnName> oldNames, List<ColumnName> newNames, int line, int col) {
        this.all = all;
        this.oldNames = oldNames;
        this.newNames = newNames;
        super(line, col);
    }
    
}
```

### SortStatement
```java
public class SortStatement extends Statement {
    List<SortSpec> sortSpecs;
    
    public SortStatement(List<SortSpec> sortSpecs, int line, int col) {
        this.sortSpecs = sortSpecs;
        super(line, col);
    }
    
}
```

### OutputStatement
```java
public class OutputStatement extends Statement {
    Expression out;
    
    public OutputStatement(Expression out, int line, int col) {
        this.out = out;
        super(line, col);
    }
    
}
```

### IfStatement
```java
//condition must be ComparisonExpr, BooleanLiteral, or LogicalExpr where the subexpressions are also these 3 options.
public class IfStatement extends Statement {
    Expressoin condition;
    Block then; 
    List<ElseIfClause> elifs; 
    Block otherwise;
    
    public IfStatement(Expression condition, Block then, List<ElseIfClause> elifs, Block otherwise, int line, int col) {
        this.comparisonExpr = comparisonExpr;
        this.then = then;
        this.elifs = elifs;
        this.otherwise = otherwise;
        super(line, col);
    }
    
}
```

### ElseIfClause
```java
//condition must be ComparisonExpr, BooleanLiteral, or LogicalExpr where the subexpressions are also these 3 options.
public class ElseIfClause extends Node {
    Expression condition;
    Block then;
    
    public ElseIfClause(Expression condition, Block then, int line, int col) {
        this.comparisonExpr = comparisonExpr;
        this.then = then;
        super(line, col);
    }
    
}
```

### Block
```java
public class Block extends Node {
    List<Statement> statements;
    
    public Block(List<Statement> statements, int line, int col) {
        this.statements = statements;
        super(line, col);
    }
    
}
```

### FunctionDefinition

```java
public class FunctionDefinition extends Statement {
    String stringName;
    List<Parameter> params;
    Block statements;

    public FunctionDefinition(String stringName, List<Parameter> params, Block statements, int line, int col) {
        this.stringName = stringName;
        this.params = params;
        this.statements = statements;
        super(line, col);
    }

}
```

### FunctionCall

```java
public class FunctionCall extends Statement {
    String name;
    List<Argument> arguments;
    Block statements;

    public FunctionCall(String name, List<Argument> arguments, Block statements, int line, int col) {
        this.name = name;
        this.arguments = arguments;
        this.statements = statements;
        super(line, col);
    }

}
```

### Expression

```java
public abstract class Expression extends Node {
    public Expression(int line, int col) {
        super(line, col);
    }

}
```

### Literal

```java
public abstract class Literal extends Expression {
    public Literal(int line, int col) {
        super(line, col);
    }

}
```

### ColumnName

```java
public class ColumnName extends Literal {
    String name;
    public ColumnLiteral(String name, int line, int col) {
        this.name = name;
        super(line, col);
    }

}
```

### StringLiteral

```java
public class StringLiteral extends Literal {
    String string;
    public StringLiteral(String string, int line, int col) {
        this.string = string;
        super(line, col);
    }

}
```

### NumberLiteral

```java
public class NumberLiteral extends Literal {
    float num;
    public StringLiteral(float num, int line, int col) {
        this.num = num;
        super(line, col);
    }

}
```

### MissingLiteral

```java
public class MissingLiteral extends Literal {
    public MissingLiteral(int line, int col) {
        super(line, col);
    }

}
```

### Operation

```java
public abstract class Operation extends Expression {
    Expression left;
    Expression right;
    public Operation(Expression left, Expression right, int line, int col) {
        this.left = left;
        this.right = right;
        super(line, col);
    }

}
```

### ArithmeticExpr

```java
public class ArithmeticExpr extends Operation {
    NumOperator op;
    public ArithmeticExpr(Expression left, NumOperator op, Expression right, int line, int col) {
        this.op = op;
        super(left, right, line, col);
    }

}
```

### ComparisonExpr

```java
public class ComparisonExpr extends Operation {
    CompOperator op;
    public ComparisonExpr(Expression left, CompOperator op, Expression right, int line, int col) {
        this.op = op;
        super(left, right, line, col);
    }

}
```

### LogicalExpr

```java
public class LogicalExpr extends Operation {
    LogicalOperator op;
    public LogicalExpr(Expression left, LogicalOperator op, Expression right, int line, int col) {
        this.op = op;
        super(left, right, line, col);
    }

}
```

### Statistics

```java
public abstract class Statistics extends Expression {
    public Statistics(int line, int col) {
        super(line, col);
    }

}
```

### MeanExpr

```java
public class MeanExpr extends Statistics {
    ColumnName column;
    public MeanExpr(ColumnName column, int line, int col) {
        this.column = column;
        super(line, col);
    }

}
```

### MedianExpr

```java
public class MedianExpr extends Statistics {
    ColumnName column;
    public MedianExpr(ColumnName column, int line, int col) {
        this.column = column;
        super(line, col);
    }

}
```

### ModeExpr

```java
public class ModeExpr extends Statistics {
    ColumnName column;
    public ModeExpr(ColumnName column, int line, int col) {
        this.column = column;
        super(line, col);
    }

}
```

### SdExpr

```java
public class SdExpr extends Statistics {
    ColumnName column;
    public SdExpr(ColumnName column, int line, int col) {
        this.column = column;
        super(line, col);
    }

}
```
### CountRowsExpr

```java
public class CountRowsExpr extends Statistics {
    ConditionExpr cond;
    public CountRowsExpr(ConditionExpr cond, int line, int col) {
        this.cond = cond;
        super(line, col);
    }

}
```

### CountColumnsExpr

```java
public class CountColumnsExpr extends Statistics {
    public CountColumnsExpr(int line, int col) {
        super(line, col);
    }

}
```

### SummaryExpr

```java
//if columns is empty, get summary of all
public class SummaryExpr extends Statistics {
    List<ColumnName> columns;
    public SummaryExpr(List<ColumnName> columns, int line, int col) {
        this.columns = columns;
        super(line, col);
    }

}
```

### Plots

```java
//groupBy may be null
public abstract class Plots extends Expression {
    ColumnName x;
    ColumnName groupBy;
    public Plots(ColumnName x, ColumnName groupBy, int line, int col) {
        this.x = x;
        this.groupBy = groupBy;
        super(line, col);
    }

}
```

### ScatterPlotExpr

```java
public class ScatterPlotExpr extends Plots {
    ColumnName y;
    public ScatterPlotExpr(ColumnName x, ColumnName y, ColumnName groupBy, int line, int col) {
        this.y = y;
        super(x, groupBy, line, col);
    }

}
```

### BarPlotExpr

```java
public class BarPlotExpr extends Plots {
    public BarPlotExpr(ColumnName x, ColumnName groupBy, int line, int col) {
        super(x, groupBy, line, col);
    }

}
```

### HistogramExpr

```java
public class HistogramExpr extends Plots {
    public HistogramExpr(ColumnName x, int line, int col) {
        super(x, null, line, col);
    }

}
```

### SortSpec

```java
public class SortSpec extends Node {
    ColumnName column;
    boolean ascending;
    public SortSpec(ColumnName column, boolean ascending, int line, int col) {
        this.column = column;
        this.ascending = ascending;
        super(line, col);
    }

}
```

### Parameter

```java
public class Parameter extends Node {
    String stringName;
    ParamType paramType;
    public Parameter(String stringName, ParamType paramType, int line, int col) {
        this.stringName = stringName;
        this.paramType = paramType;
        super(line, col);
    }

}
```

### ParameterReference

```java
public class ParameterReference extends Expression {
    String name;

    public ParameterReference(String name, int line, int col) {
        super(line, col);
        this.name = name;
    }
}


```

### Argument

```java
public class Argument extends Node {
    String name;
    Literal value;
    public Argument(String name, Litearl value, int line, int col) {
        this.name = name;
        this.value = value;
        super(line, col);
    }

}
```

### NumOperator
```java
public enum NumOperator {
    PLUS,
    MINUS,
    MULTIPLY,
    DIVIDE
}
```

### CompOperator
```java
public enum CompOperator {
    EQUALS,
    NOT_EQUALS,
    GREATER_THAN,
    GREATER_EQUAL,
    LESS_THAN,
    LESS_EQUAL
}
```

### LogicalOperator
```java
public enum LogicalOperator {
    AND,
    OR
}
```

### ParamType
```java
public enum ParamType {
    COLUMN,
    NUMBER,
    TEXT,
    BOOLEAN
}
```

## Root Node

### Program

The root node that contains all statements in the program.

```bash
load "data.csv"
output summary
```

SyntaxTree:
```
Program {
    statements: [
        LoadStatement { ... },
        OutputStatement { ... }
    ]
}
```

Validated AST:
```
Program (
    [
        LoadStatement ( ... ),
        OutputStatement ( ... )
    ]
)
```

---

## Statement Nodes

### LoadStatement

Loads a CSV file into the dataset.

```bash
load "C:\Users\Me\Documents\sales.csv"
```
SyntaxTree:
```
Program {
    statements: [
        LoadStatement {
            loadToken: Token(LOAD, "load", null, 1, 1),
            path: StringLiteral {
                value: "C:\\Users\\Me\\Documents\\sales.csv",
                token: Token(STRING_LITERAL, "\"C:\\Users\\Me\\Documents\\sales.csv\"", "C:\\Users\\Me\\Documents\\sales.csv", 1, 6)
            }
        }
    ]
}
```

Validated AST:
```
Program (
    [
        LoadStatement(
            StringLiteral(
                "C:\\Users\\Me\\Documents\\sales.csv", 
                1, 
                6
            ), 
            1, 
            1
        )
    ]
)
```

---

### UseColumnsStatement

Keeps only the specified columns.

```bash
use columns 'Region', 'Revenue'
```

SyntaxTree:
```
Program {
    statements: [
        UseColumnsStatement {
            useToken: Token(USE, "use", null, 1, 1),
            columnsToken: Token(COLUMNS, "columns", null, 1, 5),
            columns: [
                ColumnName {
                    name: "Region",
                    token: Token(COLUMN_NAME, "'Region'", "Region", 1, 13)
                },
                ColumnName {
                    name: "Revenue",
                    token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 23)
                }
            ]
        }
    ]
}
```

Validated AST:
```
Program (
    [
        UseColumnsStatement(
            [
                ColumnName(
                    "Region",
                    1,
                    13
                ),
                ColumnName(
                    "Revenue",
                    1,
                    23
                )
            ],
            1,
            1
        )
    ]
)
```

---

### DropColumnsStatement

Removes specified columns from the dataset.

```bash
drop columns 'Costs'
```

SyntaxTree:
```
Program {
    statements: [
        DropColumnsStatement {
            dropToken: Token(DROP, "drop", null, 1, 1),
            columnsToken: Token(COLUMNS, "columns", null, 1, 6),
            columns: [
                ColumnName {
                    name: "Costs",
                    token: Token(COLUMN_NAME, "'Costs'", "Costs", 1, 14)
                }
            ]
        }
    ]
}
```

Validated AST:
```
Program (
    [
        DropColumnsStatement(
            [
                ColumnName(
                    "Costs",
                    1,
                    14
                )
            ]
            1,
            1
        )
    ]
)
```

---

### KeepRowsStatement

Filters rows based on a condition, keeping matching rows.

```bash
keep rows where 'Category' = "Electronics"
```

SyntaxTree:
```
Program {
    statements: [
        KeepRowsStatement {
            keepToken: Token(KEEP, "keep", null, 1, 1),
            rowsToken: Token(ROWS, "rows", null, 1, 6),
            whereToken: Token(WHERE, "where", null, 1, 11),
            condition: ComparisonExpr {
                left: ColumnName {
                    name: "Category",
                    token: Token(COLUMN_NAME, "'Category'", "Category", 1, 17)
                },
                operator: Token(EQUALS, "=", null, 1, 28),
                right: StringLiteral {
                    value: "Electronics",
                    token: Token(STRING_LITERAL, "\"Electronics\"", "Electronics", 1, 30)
                }
            }
        }
    ]
}
```

Validated AST:
```
Program (
    [
        KeepRowsStatement(
            ComparisonExpr(
                ColumnName(
                    "Category",
                    1,
                    17
                ),
                CompOperator.EQUALS,
                StringLiteral(
                    "Electronics",
                    1,
                    30
                ),
                1,
                11
            ),
            1,
            1
        )
    ]
)
```

---

### DropRowsStatement

Filters rows based on a condition, removing matching rows.

```bash
drop rows where 'Region' = missing
```
SyntaxTree:
```
Program {
    statements: [
        DropRowsStatement {
            dropToken: Token(DROP, "drop", null, 1, 1),
            rowsToken: Token(ROWS, "rows", null, 1, 6),
            whereToken: Token(WHERE, "where", null, 1, 11),
            condition: ComparisonExpr {
                left: ColumnName {
                    name: "Region",
                    token: Token(COLUMN_NAME, "'Region'", "Region", 1, 17)
                },
                operator: Token(EQUALS, "=", null, 1, 26),
                right: MissingLiteral {
                    token: Token(MISSING, "missing", null, 1, 28)
                }
            }
        }
    ]
}
```

Validated AST:
```
Program (
    [
        DropRowsStatement(
            ComparisonExpr(
                ColumnName(
                    "Region",
                    1, 
                    17
                ),
                CompOperator.EQUALS,
                MissingLiteral(
                    1, 
                    28
                ),
                1,
                11
            ),
            1,
            1
        )
    ]
)
```

---

### NewColumnStatement

Creates a new column or overwrites an existing one.

```bash
new column 'Profit' as 'Revenue' - 'Costs'
```

SyntaxTree:
```
Program {
    statements: [
        NewColumnStatement {
            newToken: Token(NEW, "new", null, 1, 1),
            columnToken: Token(COLUMN, "column", null, 1, 5),
            columnName: ColumnName {
                name: "Profit",
                token: Token(COLUMN_NAME, "'Profit'", "Profit", 1, 12)
            },
            asToken: Token(AS, "as", null, 1, 21),
            expression: ArithmeticExpr {
                left: ColumnName {
                    name: "Revenue",
                    token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 24)
                },
                operator: Token(MINUS, "-", null, 1, 34),
                right: ColumnName {
                    name: "Costs",
                    token: Token(COLUMN_NAME, "'Costs'", "Costs", 1, 36)
                }
            }
        }
    ]
}
```

Validated AST:
```
Program (
    [
        NewColumnStatement(
            ColumnName(
                "Profit",
                1,
                12
            ),
            ArithmeticExpr(
                ColumnName(
                    "Revenue",
                    1, 
                    24
                ),
                NumOperator.MINUS,
                ColumnName(
                    "Costs",
                    1, 
                    36
                ),
                1,
                21
            ),
            1,
            1
        )
    ]
)
```

---

### RenameStatement

Renames one or more columns.

**Single column rename:**

```bash
rename 'Revenue' to 'Sales'
```

SyntaxTree:
```
Program {
    statements: [
        RenameStatement {
            renameToken: Token(RENAME, "rename", null, 1, 1),
            oldColumns: [
                ColumnName {
                    name: "Revenue",
                    token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 8)
                }
            ],
            toToken: Token(TO, "to", null, 1, 18),  // nullable if no new names
            newColumns: [
                ColumnName {
                    name: "Sales",
                    token: Token(COLUMN_NAME, "'Sales'", "Sales", 1, 21)
                }
            ],
            allToken: null  // Token(ALL, "all", null, ...) if "rename all"
        }
    ]
}
```

Validated AST:
```
Program (
    [
        RenameStatement(
            False,
            [
                ColumnName(
                    "Revenue",
                    1,
                    8
                )
            ],
            [
                ColumnName(
                    "Sales",
                    1, 
                    21
                )
            ],
            1,
            1
        )
    ]
)
```

**Rename all to snake_case (no new names):**

```bash
rename all
```

SyntaxTree:
```
Program {
    statements: [
        RenameStatement {
            renameToken: Token(RENAME, "rename", null, 1, 1),
            allToken: Token(ALL, "all", null, 1, 8),
            oldColumns: [],
            toToken: null,
            newColumns: []
        }
    ]
}
```

Validated AST:
```
Program (
    [
        RenameStatement(
            True,
            [],
            [],
            1,
            1
        )
    ]
)
```

---

### SortStatement

Sorts rows by one or more columns.

```bash
sort by 'Region':ascending, 'Revenue':descending
```

SyntaxTree:
```
Program {
    statements: [
        SortStatement {
            sortToken: Token(SORT, "sort", null, 1, 1),
            byToken: Token(BY, "by", null, 1, 6),
            sortSpecs: [
                SortSpec {
                    column: ColumnName {
                        name: "Region",
                        token: Token(COLUMN_NAME, "'Region'", "Region", 1, 9)
                    },
                    colonToken: Token(COLON, ":", null, 1, 17),  // nullable
                    direction: Token(ASCENDING, "ascending", null, 1, 18)  // nullable, defaults to ascending
                },
                SortSpec {
                    column: ColumnName {
                        name: "Revenue",
                        token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 29)
                    },
                    colonToken: Token(COLON, ":", null, 1, 38),
                    direction: Token(DESCENDING, "descending", null, 1, 39)
                }
            ]
        }
    ]
}
```

Validated AST:
```
Program (
    [
        SortStatement(
            [
                SortSpec(
                    ColumnName(
                        "Region",
                        1, 
                        9
                    ),
                    true,
                    1,
                    18
                ),
                SortSpec( {
                    ColumnName(
                        "Revenue",
                        1, 
                        29
                    ),
                    false,
                    1,
                    39
                )
            ]
        1,
        1
        )
    ]
)
```

---

### OutputStatement

Outputs a value, expression, or visualization to the results file.

```bash
output mean of 'Revenue'
```

SyntaxTree:
```
Program {
    statements: [
        OutputStatement {
            outputToken: Token(OUTPUT, "output", null, 1, 1),
            expression: MeanExpr {
                meanToken: Token(MEAN, "mean", null, 1, 8),
                ofToken: Token(OF, "of", null, 1, 13),
                column: ColumnName {
                    name: "Revenue",
                    token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 16)
                }
            }
        }
    ]
}
```

Validated AST:
```
Program (
    [
        OutputStatement(
            MeanExpr(
                ColumnName(
                    "Revenue",
                    1, 
                    16
                )
            1,
            8
            )
        1,
        1
        )
    ]
)
```

---

## Control Flow Nodes

### IfStatement

Conditional branching with optional `else if` and `otherwise` blocks.

```bash
if mean of 'Profit' < 100000:
    output scatter plot of 'Revenue' vs 'Costs'
otherwise:
    output bar chart of 'Profit'
```

SyntaxTree:
```
Program {
    statements: [
        IfStatement {
            ifToken: Token(IF, "if", null, 1, 1),
            condition: ComparisonExpr {
                left: MeanExpr {
                    meanToken: Token(MEAN, "mean", null, 1, 4),
                    ofToken: Token(OF, "of", null, 1, 9),
                    column: ColumnName {
                        name: "Profit",
                        token: Token(COLUMN_NAME, "'Profit'", "Profit", 1, 12)
                    }
                },
                operator: Token(LESS_THAN, "<", null, 1, 21),
                right: NumberLiteral {
                    value: 100000,
                    token: Token(NUMBER_LITERAL, "100000", 100000, 1, 23)
                }
            },
            thenBlock: Block {
                statements: [
                    OutputStatement {
                        outputToken: Token(OUTPUT, "output", null, 2, 5),
                        expression: ScatterPlotExpr {
                            scatterToken: Token(SCATTER, "scatter", null, 2, 12),
                            plotToken: Token(PLOT, "plot", null, 2, 20),
                            ofToken: Token(OF, "of", null, 2, 25),
                            xColumn: ColumnName {
                                name: "Revenue",
                                token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 2, 28)
                            },
                            vsToken: Token(VS, "vs", null, 2, 38),
                            yColumn: ColumnName {
                                name: "Costs",
                                token: Token(COLUMN_NAME, "'Costs'", "Costs", 2, 41)
                            },
                            byToken: null,
                            groupColumn: null
                        }
                    }
                ]
            },
            elseIfClauses: [],  // List of ElseIfClause nodes
            otherwiseToken: Token(OTHERWISE, "otherwise", null, 3, 1),
            otherwiseBlock: Block {
                statements: [
                    OutputStatement {
                        outputToken: Token(OUTPUT, "output", null, 4, 5),
                        expression: BarChartExpr {
                            barToken: Token(BAR, "bar", null, 4, 12),
                            chartToken: Token(CHART, "chart", null, 4, 16),
                            ofToken: Token(OF, "of", null, 4, 22),
                            column: ColumnName {
                                name: "Profit",
                                token: Token(COLUMN_NAME, "'Profit'", "Profit", 4, 25)
                            },
                            byToken: null,
                            groupColumn: null
                        }
                    }
                ]
            }
        }
    ]
}
```

Validated AST:
```
Program (
    [
        IfStatement(
            ComparisonExpr(
                MeanExpr(
                    ColumnName(
                        "Profit",
                        1, 
                        12
                    )
                1,
                4
                ),
                CompOperator.LESS_THAN,
                NumberLiteral(
                    100000,
                    1, 
                    23
                )
            1,
            4
            ),
            Block(
                [
                    OutputStatement(
                        ScatterPlotExpr(
                            ColumnName(
                                "Revenue",
                                2, 
                                28
                            ),
                            ColumnName(
                                "Costs",
                                2, 
                                41
                            ),
                            null,
                            null,
                            2,
                            12
                        )
                        2,
                        5
                    )
                ]
            ),
            [],  // List of ElseIfClause nodes
            Block(
                [
                    OutputStatement(
                        outputToken: Token(OUTPUT, "output", null, 4, 5),
                        BarChartExpr(
                            ColumnName(
                                "Profit",
                                4, 
                                25
                            ),
                            null,
                            null
                            4,
                            12
                        ),
                        4,
                        5
                    )
                ]
                3,
                1
            )
            1,
            1
        )
    ]
)
```

**With else if clauses:**

```bash
if count rows >= 10000:
    output summary of 'Revenue'
else if count rows >= 5000:
    output summary of 'Revenue', 'Costs'
otherwise:
    output summary
```

SyntaxTree (partial):
```
IfStatement {
    ifToken: Token(IF, ...),
    condition: ComparisonExpr { ... },
    thenBlock: Block { ... },
    elseIfClauses: [
        ElseIfClause {
            elseToken: Token(ELSE, "else", null, 3, 1),
            ifToken: Token(IF, "if", null, 3, 6),
            condition: ComparisonExpr {
                left: CountRowsExpr { ... },
                operator: Token(GREATER_THAN_EQUALS, ">=", null, 3, 21),
                right: NumberLiteral { value: 5000, ... }
            },
            block: Block { ... }
        }
    ],
    otherwiseToken: Token(OTHERWISE, ...),
    otherwiseBlock: Block { ... }
}
```

Validated AST (partial):
```
IfStatement(
    ComparisonExpr ( ... ),
    Block ( ... ),
    [
        ElseIfClause(
            ComparisonExpr(
                CountRowsExpr ( ... ),
                CompOperator.GREATER_EQUAL,
                NumberLiteral(5000, ... )
            ),
            block: Block ( ... )
            3,
            1
        )
    ],
    Block ( ... )
)
```

---

### FunctionDefinition

Defines a reusable function with optional parameters.

```bash
define CleanColumnAndScale(col:column, factor:number):
    drop rows where col = missing
    new column col as col * factor
```

SyntaxTree:
```
Program {
    statements: [
        FunctionDefinition {
            defineToken: Token(DEFINE, "define", null, 1, 1),
            name: Token(IDENTIFIER, "CleanColumnAndScale", null, 1, 8),
            leftParen: Token(LEFT_PAREN, "(", null, 1, 27),
            parameters: [
                Parameter {
                    name: Token(IDENTIFIER, "col", null, 1, 28),
                    colonToken: Token(COLON, ":", null, 1, 31),
                    type: Token(COLUMN_TYPE, "column", null, 1, 32)
                },
                Parameter {
                    name: Token(IDENTIFIER, "factor", null, 1, 40),
                    colonToken: Token(COLON, ":", null, 1, 46),
                    type: Token(NUMBER_TYPE, "number", null, 1, 47)
                }
            ],
            rightParen: Token(RIGHT_PAREN, ")", null, 1, 53),
            colonToken: Token(COLON, ":", null, 1, 54),
            body: Block {
                statements: [
                    DropRowsStatement {
                        dropToken: Token(DROP, "drop", null, 2, 5),
                        rowsToken: Token(ROWS, "rows", null, 2, 10),
                        whereToken: Token(WHERE, "where", null, 2, 15),
                        condition: ComparisonExpr {
                            left: ParameterReference {
                                name: "col",
                                token: Token(IDENTIFIER, "col", null, 2, 21)
                            },
                            operator: Token(EQUALS, "=", null, 2, 25),
                            right: MissingLiteral {
                                token: Token(MISSING, "missing", null, 2, 27)
                            }
                        }
                    },
                    NewColumnStatement {
                        newToken: Token(NEW, "new", null, 3, 5),
                        columnToken: Token(COLUMN, "column", null, 3, 9),
                        columnName: ParameterReference {
                            name: "col",
                            token: Token(IDENTIFIER, "col", null, 3, 16)
                        },
                        asToken: Token(AS, "as", null, 3, 20),
                        expression: ArithmeticExpr {
                            left: ParameterReference {
                                name: "col",
                                token: Token(IDENTIFIER, "col", null, 3, 23)
                            },
                            operator: Token(MULTIPLY, "*", null, 3, 27),
                            right: ParameterReference {
                                name: "factor",
                                token: Token(IDENTIFIER, "factor", null, 3, 29)
                            }
                        }
                    }
                ]
            }
        }
    ]
}
```

Validated AST:
```
Program(
    [
        FunctionDefinition(
            "CleanColumnAndScale",
            [
                Parameter(
                    "col",
                    ParamType.COLUMN
                ),
                Parameter(
                    "factor",
                    ParamType.NUMBER
                )
            ],
            Block(
                [
                    DropRowsStatement(
                        ComparisonExpr(
                            ParameterReference(
                                "col",
                                2, 
                                21
                            ),
                            CompOperator.EQUALS,
                            MissingLiteral(2, 27)
                        )
                    ),
                    NewColumnStatement(
                        ParameterReference( {
                            "col",
                            3, 
                            16
                        ),
                        ArithmeticExpr(
                            ParameterReference(
                                "col",
                                3, 
                                23
                            ),
                            NumOperator.MULTIPLY,
                            ParameterReference( 
                                "factor",
                                3, 
                                29
                            )
                        )
                        3,
                        5
                    )
                ]
            )
        }
    ]
)
```

---

### FunctionCall

Invokes a previously defined function.

```bash
CleanColumnAndScale(col:'Revenue', factor:10)
```

SyntaxTree:
```
Program {
    statements: [
        FunctionCall {
            name: Token(IDENTIFIER, "CleanColumnAndScale", null, 1, 1),
            leftParen: Token(LEFT_PAREN, "(", null, 1, 20),
            arguments: [
                Argument {
                    name: Token(IDENTIFIER, "col", null, 1, 21),
                    colonToken: Token(COLON, ":", null, 1, 24),
                    value: ColumnName {
                        name: "Revenue",
                        token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 25)
                    }
                },
                Argument {
                    name: Token(IDENTIFIER, "factor", null, 1, 36),
                    colonToken: Token(COLON, ":", null, 1, 42),
                    value: NumberLiteral {
                        value: 10,
                        token: Token(NUMBER_LITERAL, "10", 10, 1, 43)
                    }
                }
            ],
            rightParen: Token(RIGHT_PAREN, ")", null, 1, 45)
        }
    ]
}
```

Validated AST:
```
Program (
    [
        FunctionCall(
            "CleanColumnAndScale",
            [
                Argument(
                    "col",
                    ColumnName( 
                        "Revenue",
                        1, 
                        25
                    )
                ),
                Argument(
                    "factor",
                    NumberLiteral(
                        10,
                        1, 
                        43
                    )
                )
            ]
        )
    ]
)
```

**Function call without parameters:**

```bash
CreateSalesReport()
```
SyntaxTree:
```
Program {
    statements: [
        FunctionCall {
            name: Token(IDENTIFIER, "CreateSalesReport", null, 1, 1),
            leftParen: Token(LEFT_PAREN, "(", null, 1, 18),
            arguments: [],
            rightParen: Token(RIGHT_PAREN, ")", null, 1, 19)
        }
    ]
}
```

Validated AST:
```
Program (
    statements: [
        FunctionCall(
            "CreateSalesReport",
            [],
            1,
            1
        )
    ]
)
```

---

## Node Type Summary

| Category | Node Types |
|----------|------------|
| **Root** | Program |
| **Statements** | LoadStatement, UseColumnsStatement, DropColumnsStatement, KeepRowsStatement, DropRowsStatement, NewColumnStatement, RenameStatement, SortStatement, OutputStatement |
| **Control Flow** | IfStatement, ElseIfClause, FunctionDefinition, FunctionCall, Block |
| **Literals** | ColumnName, StringLiteral, NumberLiteral, BooleanLiteral, MissingLiteral, ParameterReference |
| **Operations** | ArithmeticExpr, ComparisonExpr, LogicalExpr, ParenExpr |
| **Statistics** | MeanExpr, MedianExpr, ModeExpr, SdExpr, CountRowsExpr, CountColumnsExpr |
| **Outputs** | SummaryExpr, ScatterPlotExpr, BarChartExpr, HistogramExpr |
| **Helpers** | SortSpec, Parameter, Argument |
