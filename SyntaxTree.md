# SyntaxTree Node Definitions

This document defines all node types needed to represent the synax of the DSL. Each node definition includes:
1. DSL code example
2. Tokenized form (`List<Token>`)
3. Expected SyntaxTree structure

---

## Table of Contents

1. [Root Node](#root-node)
2. [Statement Nodes](#statement-nodes)
3. [Control Flow Nodes](#control-flow-nodes)
4. [Expression Nodes](#expression-nodes)
5. [Statistic Expressions](#statistic-expressions)
6. [Output Expressions](#output-expressions)
7. [Helper Nodes](#helper-nodes)
8. [Complex Examples](#complex-examples)

---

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

---

## Statement Nodes

### LoadStatement

Loads a CSV file into the dataset.

```bash
load "C:\Users\Me\Documents\sales.csv"
```

List<Token>:
```
[
  Token(LOAD, "load", null, 1, 1),
  Token(STRING_LITERAL, "\"C:\\Users\\Me\\Documents\\sales.csv\"", "C:\\Users\\Me\\Documents\\sales.csv", 1, 6),
  Token(NEWLINE, "\n", null, 1, 42),
  Token(EOF, "", null, 2, 1)
]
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

---

### UseColumnsStatement

Keeps only the specified columns.

```bash
use columns 'Region', 'Revenue'
```

List<Token>:
```
[
  Token(USE, "use", null, 1, 1),
  Token(COLUMNS, "columns", null, 1, 5),
  Token(COLUMN_NAME, "'Region'", "Region", 1, 13),
  Token(COMMA, ",", null, 1, 21),
  Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 23),
  Token(NEWLINE, "\n", null, 1, 32),
  Token(EOF, "", null, 2, 1)
]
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

---

### DropColumnsStatement

Removes specified columns from the dataset.

```bash
drop columns 'Costs'
```

List<Token>:
```
[
  Token(DROP, "drop", null, 1, 1),
  Token(COLUMNS, "columns", null, 1, 6),
  Token(COLUMN_NAME, "'Costs'", "Costs", 1, 14),
  Token(NEWLINE, "\n", null, 1, 21),
  Token(EOF, "", null, 2, 1)
]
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

---

### KeepRowsStatement

Filters rows based on a condition, keeping matching rows.

```bash
keep rows where 'Category' = "Electronics"
```

List<Token>:
```
[
  Token(KEEP, "keep", null, 1, 1),
  Token(ROWS, "rows", null, 1, 6),
  Token(WHERE, "where", null, 1, 11),
  Token(COLUMN_NAME, "'Category'", "Category", 1, 17),
  Token(EQUALS, "=", null, 1, 28),
  Token(STRING_LITERAL, "\"Electronics\"", "Electronics", 1, 30),
  Token(NEWLINE, "\n", null, 1, 43),
  Token(EOF, "", null, 2, 1)
]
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

---

### DropRowsStatement

Filters rows based on a condition, removing matching rows.

```bash
drop rows where 'Region' = missing
```

List<Token>:
```
[
  Token(DROP, "drop", null, 1, 1),
  Token(ROWS, "rows", null, 1, 6),
  Token(WHERE, "where", null, 1, 11),
  Token(COLUMN_NAME, "'Region'", "Region", 1, 17),
  Token(EQUALS, "=", null, 1, 26),
  Token(MISSING, "missing", null, 1, 28),
  Token(NEWLINE, "\n", null, 1, 35),
  Token(EOF, "", null, 2, 1)
]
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

---

### NewColumnStatement

Creates a new column or overwrites an existing one.

```bash
new column 'Profit' as 'Revenue' - 'Costs'
```

List<Token>:
```
[
  Token(NEW, "new", null, 1, 1),
  Token(COLUMN, "column", null, 1, 5),
  Token(COLUMN_NAME, "'Profit'", "Profit", 1, 12),
  Token(AS, "as", null, 1, 21),
  Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 24),
  Token(MINUS, "-", null, 1, 34),
  Token(COLUMN_NAME, "'Costs'", "Costs", 1, 36),
  Token(NEWLINE, "\n", null, 1, 43),
  Token(EOF, "", null, 2, 1)
]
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

---

### RenameStatement

Renames one or more columns.

**Single column rename:**

```bash
rename 'Revenue' to 'Sales'
```

List<Token>:
```
[
  Token(RENAME, "rename", null, 1, 1),
  Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 8),
  Token(TO, "to", null, 1, 18),
  Token(COLUMN_NAME, "'Sales'", "Sales", 1, 21),
  Token(NEWLINE, "\n", null, 1, 28),
  Token(EOF, "", null, 2, 1)
]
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

---

### SortStatement

Sorts rows by one or more columns.

```bash
sort by 'Region':ascending, 'Revenue':descending
```

List<Token>:
```
[
  Token(SORT, "sort", null, 1, 1),
  Token(BY, "by", null, 1, 6),
  Token(COLUMN_NAME, "'Region'", "Region", 1, 9),
  Token(COLON, ":", null, 1, 17),
  Token(ASCENDING, "ascending", null, 1, 18),
  Token(COMMA, ",", null, 1, 27),
  Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 29),
  Token(COLON, ":", null, 1, 38),
  Token(DESCENDING, "descending", null, 1, 39),
  Token(NEWLINE, "\n", null, 1, 49),
  Token(EOF, "", null, 2, 1)
]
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

---

### OutputStatement

Outputs a value, expression, or visualization to the results file.

```bash
output mean of 'Revenue'
```

List<Token>:
```
[
  Token(OUTPUT, "output", null, 1, 1),
  Token(MEAN, "mean", null, 1, 8),
  Token(OF, "of", null, 1, 13),
  Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 16),
  Token(NEWLINE, "\n", null, 1, 25),
  Token(EOF, "", null, 2, 1)
]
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

List<Token>:
```
[
  Token(IF, "if", null, 1, 1),
  Token(MEAN, "mean", null, 1, 4),
  Token(OF, "of", null, 1, 9),
  Token(COLUMN_NAME, "'Profit'", "Profit", 1, 12),
  Token(LESS_THAN, "<", null, 1, 21),
  Token(NUMBER_LITERAL, "100000", 100000, 1, 23),
  Token(COLON, ":", null, 1, 29),
  Token(NEWLINE, "\n", null, 1, 30),
  Token(INDENT, "    ", null, 2, 1),
  Token(OUTPUT, "output", null, 2, 5),
  Token(SCATTER, "scatter", null, 2, 12),
  Token(PLOT, "plot", null, 2, 20),
  Token(OF, "of", null, 2, 25),
  Token(COLUMN_NAME, "'Revenue'", "Revenue", 2, 28),
  Token(VS, "vs", null, 2, 38),
  Token(COLUMN_NAME, "'Costs'", "Costs", 2, 41),
  Token(NEWLINE, "\n", null, 2, 48),
  Token(DEDENT, "", null, 3, 1),
  Token(OTHERWISE, "otherwise", null, 3, 1),
  Token(COLON, ":", null, 3, 10),
  Token(NEWLINE, "\n", null, 3, 11),
  Token(INDENT, "    ", null, 4, 1),
  Token(OUTPUT, "output", null, 4, 5),
  Token(BAR, "bar", null, 4, 12),
  Token(CHART, "chart", null, 4, 16),
  Token(OF, "of", null, 4, 22),
  Token(COLUMN_NAME, "'Profit'", "Profit", 4, 25),
  Token(NEWLINE, "\n", null, 4, 33),
  Token(DEDENT, "", null, 5, 1),
  Token(EOF, "", null, 5, 1)
]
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

---

### FunctionDefinition

Defines a reusable function with optional parameters.

```bash
define CleanColumnAndScale(col:column, factor:number):
    drop rows where col = missing
    new column col as col * factor
```

List<Token>:
```
[
  Token(DEFINE, "define", null, 1, 1),
  Token(IDENTIFIER, "CleanColumnAndScale", null, 1, 8),
  Token(LEFT_PAREN, "(", null, 1, 27),
  Token(IDENTIFIER, "col", null, 1, 28),
  Token(COLON, ":", null, 1, 31),
  Token(COLUMN_TYPE, "column", null, 1, 32),
  Token(COMMA, ",", null, 1, 38),
  Token(IDENTIFIER, "factor", null, 1, 40),
  Token(COLON, ":", null, 1, 46),
  Token(NUMBER_TYPE, "number", null, 1, 47),
  Token(RIGHT_PAREN, ")", null, 1, 53),
  Token(COLON, ":", null, 1, 54),
  Token(NEWLINE, "\n", null, 1, 55),
  Token(INDENT, "    ", null, 2, 1),
  Token(DROP, "drop", null, 2, 5),
  Token(ROWS, "rows", null, 2, 10),
  Token(WHERE, "where", null, 2, 15),
  Token(IDENTIFIER, "col", null, 2, 21),
  Token(EQUALS, "=", null, 2, 25),
  Token(MISSING, "missing", null, 2, 27),
  Token(NEWLINE, "\n", null, 2, 34),
  Token(NEW, "new", null, 3, 5),
  Token(COLUMN, "column", null, 3, 9),
  Token(IDENTIFIER, "col", null, 3, 16),
  Token(AS, "as", null, 3, 20),
  Token(IDENTIFIER, "col", null, 3, 23),
  Token(MULTIPLY, "*", null, 3, 27),
  Token(IDENTIFIER, "factor", null, 3, 29),
  Token(NEWLINE, "\n", null, 3, 35),
  Token(DEDENT, "", null, 4, 1),
  Token(EOF, "", null, 4, 1)
]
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

---

### FunctionCall

Invokes a previously defined function.

```bash
CleanColumnAndScale(col:'Revenue', factor:10)
```

List<Token>:
```
[
  Token(IDENTIFIER, "CleanColumnAndScale", null, 1, 1),
  Token(LEFT_PAREN, "(", null, 1, 20),
  Token(IDENTIFIER, "col", null, 1, 21),
  Token(COLON, ":", null, 1, 24),
  Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 25),
  Token(COMMA, ",", null, 1, 34),
  Token(IDENTIFIER, "factor", null, 1, 36),
  Token(COLON, ":", null, 1, 42),
  Token(NUMBER_LITERAL, "10", 10, 1, 43),
  Token(RIGHT_PAREN, ")", null, 1, 45),
  Token(NEWLINE, "\n", null, 1, 46),
  Token(EOF, "", null, 2, 1)
]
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

---

## Expression Nodes

### ColumnName

A reference to a column in the dataset.

```bash
'Revenue'
```

SyntaxTree:
```
ColumnName {
    name: "Revenue",
    token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 1)
}
```

---

### StringLiteral

A string value enclosed in double quotes.

```bash
"Electronics"
```

SyntaxTree:
```
StringLiteral {
    value: "Electronics",
    token: Token(STRING_LITERAL, "\"Electronics\"", "Electronics", 1, 1)
}
```

---

### NumberLiteral

A numeric value (integer or decimal).

```bash
100000
```

SyntaxTree:
```
NumberLiteral {
    value: 100000,
    token: Token(NUMBER_LITERAL, "100000", 100000, 1, 1)
}
```

---

### BooleanLiteral

A boolean value (`true` or `false`).

```bash
true
```

SyntaxTree:
```
BooleanLiteral {
    value: true,
    token: Token(TRUE, "true", null, 1, 1)
}
```

---

### MissingLiteral

The special `missing` keyword for null/N/A values.

```bash
missing
```

SyntaxTree:
```
MissingLiteral {
    token: Token(MISSING, "missing", null, 1, 1)
}
```

---

### ParameterReference

A reference to a function parameter (used within function bodies).

```bash
col
```

SyntaxTree:
```
ParameterReference {
    name: "col",
    token: Token(IDENTIFIER, "col", null, 1, 1)
}
```

---

### ArithmeticExpr

Binary arithmetic operations: `+`, `-`, `*`, `/`.

```bash
'Revenue' * 10
```

SyntaxTree:
```
ArithmeticExpr {
    left: ColumnName {
        name: "Revenue",
        token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 1)
    },
    operator: Token(MULTIPLY, "*", null, 1, 11),
    right: NumberLiteral {
        value: 10,
        token: Token(NUMBER_LITERAL, "10", 10, 1, 13)
    }
}
```

---

### ComparisonExpr

Comparison operations: `=`, `!=`, `>`, `>=`, `<`, `<=`.

```bash
'Price' < 20
```

SyntaxTree:
```
ComparisonExpr {
    left: ColumnName {
        name: "Price",
        token: Token(COLUMN_NAME, "'Price'", "Price", 1, 1)
    },
    operator: Token(LESS_THAN, "<", null, 1, 9),
    right: NumberLiteral {
        value: 20,
        token: Token(NUMBER_LITERAL, "20", 20, 1, 11)
    }
}
```

---

### LogicalExpr

Logical operations: `and`, `or`.

```bash
'Region' = "BC" and 'Price' < 20
```

List<Token>:
```
[
  Token(COLUMN_NAME, "'Region'", "Region", 1, 1),
  Token(EQUALS, "=", null, 1, 10),
  Token(STRING_LITERAL, "\"BC\"", "BC", 1, 12),
  Token(AND, "and", null, 1, 17),
  Token(COLUMN_NAME, "'Price'", "Price", 1, 21),
  Token(LESS_THAN, "<", null, 1, 29),
  Token(NUMBER_LITERAL, "20", 20, 1, 31)
]
```

SyntaxTree:
```
LogicalExpr {
    left: ComparisonExpr {
        left: ColumnName {
            name: "Region",
            token: Token(COLUMN_NAME, "'Region'", "Region", 1, 1)
        },
        operator: Token(EQUALS, "=", null, 1, 10),
        right: StringLiteral {
            value: "BC",
            token: Token(STRING_LITERAL, "\"BC\"", "BC", 1, 12)
        }
    },
    operator: Token(AND, "and", null, 1, 17),
    right: ComparisonExpr {
        left: ColumnName {
            name: "Price",
            token: Token(COLUMN_NAME, "'Price'", "Price", 1, 21)
        },
        operator: Token(LESS_THAN, "<", null, 1, 29),
        right: NumberLiteral {
            value: 20,
            token: Token(NUMBER_LITERAL, "20", 20, 1, 31)
        }
    }
}
```

---

### ParenExpr

Parenthesized expression for grouping.

```bash
('Revenue' != missing)
```

SyntaxTree:
```
ParenExpr {
    leftParen: Token(LEFT_PAREN, "(", null, 1, 1),
    expression: ComparisonExpr {
        left: ColumnName {
            name: "Revenue",
            token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 2)
        },
        operator: Token(NOT_EQUALS, "!=", null, 1, 12),
        right: MissingLiteral {
            token: Token(MISSING, "missing", null, 1, 15)
        }
    },
    rightParen: Token(RIGHT_PAREN, ")", null, 1, 22)
}
```

---

## Statistic Expressions

### MeanExpr

Computes the mean of a column.

```bash
mean of 'Revenue'
```

SyntaxTree:
```
MeanExpr {
    meanToken: Token(MEAN, "mean", null, 1, 1),
    ofToken: Token(OF, "of", null, 1, 6),
    column: ColumnName {
        name: "Revenue",
        token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 9)
    }
}
```

---

### MedianExpr

Computes the median of a column.

```bash
median of 'Revenue'
```

SyntaxTree:
```
MedianExpr {
    medianToken: Token(MEDIAN, "median", null, 1, 1),
    ofToken: Token(OF, "of", null, 1, 8),
    column: ColumnName {
        name: "Revenue",
        token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 11)
    }
}
```

---

### ModeExpr

Computes the mode of a column.

```bash
mode of 'Region'
```

SyntaxTree:
```
ModeExpr {
    modeToken: Token(MODE, "mode", null, 1, 1),
    ofToken: Token(OF, "of", null, 1, 6),
    column: ColumnName {
        name: "Region",
        token: Token(COLUMN_NAME, "'Region'", "Region", 1, 9)
    }
}
```

---

### SdExpr

Computes the standard deviation of a column.

```bash
sd of 'Revenue'
```

SyntaxTree:
```
SdExpr {
    sdToken: Token(SD, "sd", null, 1, 1),
    ofToken: Token(OF, "of", null, 1, 4),
    column: ColumnName {
        name: "Revenue",
        token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 7)
    }
}
```

---

### CountRowsExpr

Counts rows, optionally with a condition.

**Without condition:**

```bash
count rows
```

SyntaxTree:
```
CountRowsExpr {
    countToken: Token(COUNT, "count", null, 1, 1),
    rowsToken: Token(ROWS, "rows", null, 1, 7),
    whereToken: null,
    condition: null
}
```

**With condition:**

```bash
count rows where 'Region' = "BC"
```

SyntaxTree:
```
CountRowsExpr {
    countToken: Token(COUNT, "count", null, 1, 1),
    rowsToken: Token(ROWS, "rows", null, 1, 7),
    whereToken: Token(WHERE, "where", null, 1, 12),
    condition: ComparisonExpr {
        left: ColumnName {
            name: "Region",
            token: Token(COLUMN_NAME, "'Region'", "Region", 1, 18)
        },
        operator: Token(EQUALS, "=", null, 1, 27),
        right: StringLiteral {
            value: "BC",
            token: Token(STRING_LITERAL, "\"BC\"", "BC", 1, 29)
        }
    }
}
```

---

### CountColumnsExpr

Counts the number of columns in the dataset.

```bash
count columns
```

SyntaxTree:
```
CountColumnsExpr {
    countToken: Token(COUNT, "count", null, 1, 1),
    columnsToken: Token(COLUMNS, "columns", null, 1, 7)
}
```

---

## Output Expressions

### SummaryExpr

Generates summary statistics for columns.

**With specific columns:**

```bash
summary of 'Revenue', 'Costs'
```

List<Token>:
```
[
  Token(SUMMARY, "summary", null, 1, 1),
  Token(OF, "of", null, 1, 9),
  Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 12),
  Token(COMMA, ",", null, 1, 21),
  Token(COLUMN_NAME, "'Costs'", "Costs", 1, 23)
]
```

SyntaxTree:
```
SummaryExpr {
    summaryToken: Token(SUMMARY, "summary", null, 1, 1),
    ofToken: Token(OF, "of", null, 1, 9),  // nullable
    columns: [
        ColumnName {
            name: "Revenue",
            token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 12)
        },
        ColumnName {
            name: "Costs",
            token: Token(COLUMN_NAME, "'Costs'", "Costs", 1, 23)
        }
    ]
}
```

**Without columns (entire dataset):**

```bash
summary
```

SyntaxTree:
```
SummaryExpr {
    summaryToken: Token(SUMMARY, "summary", null, 1, 1),
    ofToken: null,
    columns: []
}
```

---

### ScatterPlotExpr

Creates a scatter plot visualization.

**Basic scatter plot:**

```bash
scatter plot of 'Revenue' vs 'Costs'
```

SyntaxTree:
```
ScatterPlotExpr {
    scatterToken: Token(SCATTER, "scatter", null, 1, 1),
    plotToken: Token(PLOT, "plot", null, 1, 9),
    ofToken: Token(OF, "of", null, 1, 14),
    xColumn: ColumnName {
        name: "Revenue",
        token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 17)
    },
    vsToken: Token(VS, "vs", null, 1, 27),
    yColumn: ColumnName {
        name: "Costs",
        token: Token(COLUMN_NAME, "'Costs'", "Costs", 1, 30)
    },
    byToken: null,
    groupColumn: null
}
```

**Colored scatter plot (with grouping):**

```bash
scatter plot of 'Revenue' vs 'Costs' by 'Region'
```

SyntaxTree:
```
ScatterPlotExpr {
    scatterToken: Token(SCATTER, "scatter", null, 1, 1),
    plotToken: Token(PLOT, "plot", null, 1, 9),
    ofToken: Token(OF, "of", null, 1, 14),
    xColumn: ColumnName {
        name: "Revenue",
        token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 17)
    },
    vsToken: Token(VS, "vs", null, 1, 27),
    yColumn: ColumnName {
        name: "Costs",
        token: Token(COLUMN_NAME, "'Costs'", "Costs", 1, 30)
    },
    byToken: Token(BY, "by", null, 1, 38),
    groupColumn: ColumnName {
        name: "Region",
        token: Token(COLUMN_NAME, "'Region'", "Region", 1, 41)
    }
}
```

---

### BarChartExpr

Creates a bar chart visualization.

**Basic bar chart:**

```bash
bar chart of 'Region'
```

SyntaxTree:
```
BarChartExpr {
    barToken: Token(BAR, "bar", null, 1, 1),
    chartToken: Token(CHART, "chart", null, 1, 5),
    ofToken: Token(OF, "of", null, 1, 11),
    column: ColumnName {
        name: "Region",
        token: Token(COLUMN_NAME, "'Region'", "Region", 1, 14)
    },
    byToken: null,
    groupColumn: null
}
```

**Colored bar chart (with grouping):**

```bash
bar chart of 'Revenue' by 'Region'
```

SyntaxTree:
```
BarChartExpr {
    barToken: Token(BAR, "bar", null, 1, 1),
    chartToken: Token(CHART, "chart", null, 1, 5),
    ofToken: Token(OF, "of", null, 1, 11),
    column: ColumnName {
        name: "Revenue",
        token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 14)
    },
    byToken: Token(BY, "by", null, 1, 24),
    groupColumn: ColumnName {
        name: "Region",
        token: Token(COLUMN_NAME, "'Region'", "Region", 1, 27)
    }
}
```

---

### HistogramExpr

Creates a histogram visualization.

```bash
histogram of 'Revenue'
```

SyntaxTree:
```
HistogramExpr {
    histogramToken: Token(HISTOGRAM, "histogram", null, 1, 1),
    ofToken: Token(OF, "of", null, 1, 11),
    column: ColumnName {
        name: "Revenue",
        token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 14)
    }
}
```

---

## Helper Nodes

### Block

A list of statements with consistent indentation (used in if/function bodies).

```
Block {
    statements: [
        Statement { ... },
        Statement { ... }
    ]
}
```

---

### SortSpec

Specifies a column and sort direction for sorting.

```
SortSpec {
    column: ColumnName { ... },
    colonToken: Token(COLON, ":", ...) | null,
    direction: Token(ASCENDING|DESCENDING, ...) | null  // defaults to ascending
}
```

---

### Parameter

A parameter in a function definition.

```
Parameter {
    name: Token(IDENTIFIER, "col", null, 1, 28),
    colonToken: Token(COLON, ":", null, 1, 31),
    type: Token(COLUMN_TYPE|NUMBER_TYPE|TEXT_TYPE|BOOLEAN_TYPE, ...)
}
```

**Parameter types:** `column`, `number`, `text`, `boolean`

---

### Argument

An argument in a function call.

```
Argument {
    name: Token(IDENTIFIER, "col", null, 1, 21),
    colonToken: Token(COLON, ":", null, 1, 24),
    value: Expression { ... }  // ColumnName, StringLiteral, NumberLiteral, or BooleanLiteral
}
```

---

### ElseIfClause

An `else if` clause within an IfStatement.

```
ElseIfClause {
    elseToken: Token(ELSE, "else", null, 3, 1),
    ifToken: Token(IF, "if", null, 3, 6),
    condition: Expression { ... },
    block: Block { ... }
}
```

---

## Complex Examples

### Function with Conditional Logic

This example demonstrates nested structures with a function definition containing conditional branching.

```bash
define FilterByStatus(status:text, includeNA:boolean):
    if includeNA:
        keep rows where 'Status' = status or 'Status' = missing
    otherwise:
        keep rows where 'Status' = status
```

SyntaxTree:
```
Program {
    statements: [
        FunctionDefinition {
            defineToken: Token(DEFINE, "define", null, 1, 1),
            name: Token(IDENTIFIER, "FilterByStatus", null, 1, 8),
            leftParen: Token(LEFT_PAREN, "(", null, 1, 22),
            parameters: [
                Parameter {
                    name: Token(IDENTIFIER, "status", null, 1, 23),
                    colonToken: Token(COLON, ":", null, 1, 29),
                    type: Token(TEXT_TYPE, "text", null, 1, 30)
                },
                Parameter {
                    name: Token(IDENTIFIER, "includeNA", null, 1, 36),
                    colonToken: Token(COLON, ":", null, 1, 45),
                    type: Token(BOOLEAN_TYPE, "boolean", null, 1, 46)
                }
            ],
            rightParen: Token(RIGHT_PAREN, ")", null, 1, 53),
            colonToken: Token(COLON, ":", null, 1, 54),
            body: Block {
                statements: [
                    IfStatement {
                        ifToken: Token(IF, "if", null, 2, 5),
                        condition: ParameterReference {
                            name: "includeNA",
                            token: Token(IDENTIFIER, "includeNA", null, 2, 8)
                        },
                        thenBlock: Block {
                            statements: [
                                KeepRowsStatement {
                                    keepToken: Token(KEEP, "keep", null, 3, 9),
                                    rowsToken: Token(ROWS, "rows", null, 3, 14),
                                    whereToken: Token(WHERE, "where", null, 3, 19),
                                    condition: LogicalExpr {
                                        left: ComparisonExpr {
                                            left: ColumnName {
                                                name: "Status",
                                                token: Token(COLUMN_NAME, "'Status'", "Status", 3, 25)
                                            },
                                            operator: Token(EQUALS, "=", null, 3, 34),
                                            right: ParameterReference {
                                                name: "status",
                                                token: Token(IDENTIFIER, "status", null, 3, 36)
                                            }
                                        },
                                        operator: Token(OR, "or", null, 3, 43),
                                        right: ComparisonExpr {
                                            left: ColumnName {
                                                name: "Status",
                                                token: Token(COLUMN_NAME, "'Status'", "Status", 3, 46)
                                            },
                                            operator: Token(EQUALS, "=", null, 3, 55),
                                            right: MissingLiteral {
                                                token: Token(MISSING, "missing", null, 3, 57)
                                            }
                                        }
                                    }
                                }
                            ]
                        },
                        elseIfClauses: [],
                        otherwiseToken: Token(OTHERWISE, "otherwise", null, 4, 5),
                        otherwiseBlock: Block {
                            statements: [
                                KeepRowsStatement {
                                    keepToken: Token(KEEP, "keep", null, 5, 5),
                                    rowsToken: Token(ROWS, "rows", null, 5, 10),
                                    whereToken: Token(WHERE, "where", null, 5, 15),
                                    condition: ComparisonExpr {
                                        left: ColumnName {
                                            name: "Status",
                                            token: Token(COLUMN_NAME, "'Status'", "Status", 5, 21)
                                        },
                                        operator: Token(EQUALS, "=", null, 5, 30),
                                        right: ParameterReference {
                                            name: "status",
                                            token: Token(IDENTIFIER, "status", null, 5, 32)
                                        }
                                    }
                                }
                            ]
                        }
                    }
                ]
            }
        }
    ]
}
```

---

### Complex Condition with Nested Parentheses

```bash
keep rows where ('Region' = "BC" and 'Price' < 20) or 'Region' = "Alberta"
```

SyntaxTree:
```
Program {
    statements: [
        KeepRowsStatement {
            keepToken: Token(KEEP, "keep", null, 1, 1),
            rowsToken: Token(ROWS, "rows", null, 1, 6),
            whereToken: Token(WHERE, "where", null, 1, 11),
            condition: LogicalExpr {
                left: ParenExpr {
                    leftParen: Token(LEFT_PAREN, "(", null, 1, 17),
                    expression: LogicalExpr {
                        left: ComparisonExpr {
                            left: ColumnName {
                                name: "Region",
                                token: Token(COLUMN_NAME, "'Region'", "Region", 1, 18)
                            },
                            operator: Token(EQUALS, "=", null, 1, 27),
                            right: StringLiteral {
                                value: "BC",
                                token: Token(STRING_LITERAL, "\"BC\"", "BC", 1, 29)
                            }
                        },
                        operator: Token(AND, "and", null, 1, 34),
                        right: ComparisonExpr {
                            left: ColumnName {
                                name: "Price",
                                token: Token(COLUMN_NAME, "'Price'", "Price", 1, 38)
                            },
                            operator: Token(LESS_THAN, "<", null, 1, 46),
                            right: NumberLiteral {
                                value: 20,
                                token: Token(NUMBER_LITERAL, "20", 20, 1, 48)
                            }
                        }
                    },
                    rightParen: Token(RIGHT_PAREN, ")", null, 1, 50)
                },
                operator: Token(OR, "or", null, 1, 52),
                right: ComparisonExpr {
                    left: ColumnName {
                        name: "Region",
                        token: Token(COLUMN_NAME, "'Region'", "Region", 1, 55)
                    },
                    operator: Token(EQUALS, "=", null, 1, 64),
                    right: StringLiteral {
                        value: "Alberta",
                        token: Token(STRING_LITERAL, "\"Alberta\"", "Alberta", 1, 66)
                    }
                }
            }
        }
    ]
}
```

---

### Comparison Using Statistic in Condition

```bash
keep rows where 'Profit' > mean of 'Profit'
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
                    name: "Profit",
                    token: Token(COLUMN_NAME, "'Profit'", "Profit", 1, 17)
                },
                operator: Token(GREATER_THAN, ">", null, 1, 26),
                right: MeanExpr {
                    meanToken: Token(MEAN, "mean", null, 1, 28),
                    ofToken: Token(OF, "of", null, 1, 33),
                    column: ColumnName {
                        name: "Profit",
                        token: Token(COLUMN_NAME, "'Profit'", "Profit", 1, 36)
                    }
                }
            }
        }
    ]
}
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
