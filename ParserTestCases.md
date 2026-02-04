# Parser Test Cases

This document contains test cases extracted from `ParserTest.java`.

---

## testFunctionDefinitionWithNestedIfOtherwise

### DSL
```
define FilterByStatus(status:text, includeNA:boolean):
if includeNA:
keep rows where 'Status' = status or 'Status' = missing
otherwise:
keep rows where 'Status' = status
```

### Expected AST
```
Program {
    statements: [
        FunctionDefinition {
            defineToken: Token(DEFINE, "define", null, 1, 1),
            leftParen: Token(LPAREN, "(", null, 1, 22),
            rightParen: Token(RPAREN, ")", null, 1, 53),
            body: Block {
                statements: [
                    IfStatement {
                        ifToken: Token(IF, "if", null, 2, 5),
                        thenBlock: Block {
                            statements: [
                                KeepRowsStatement {
                                    keepToken: Token(KEEP, "keep", null, 3, 9),
                                    rowsToken: Token(ROWS, "rows", null, 3, 14),
                                    whereToken: Token(WHERE, "where", null, 3, 19),
                                    condition: LogicalExpr {
                                        operator: Token(OR, "or", null, 3, 43),
                                        left: ComparisonExpr {
                                            operator: Token(EQUALS, "=", null, 3, 34),
                                            left: ColumnName {
                                                token: Token(COLUMN_NAME, "'Status'", Status, 3, 25),
                                                name: "Status"
                                            },
                                            right: ParameterReference {
                                                token: Token(IDENTIFIER, "status", null, 3, 36),
                                                name: "status"
                                            }
                                        },
                                        right: ComparisonExpr {
                                            operator: Token(EQUALS, "=", null, 3, 55),
                                            left: ColumnName {
                                                token: Token(COLUMN_NAME, "'Status'", Status, 3, 46),
                                                name: "Status"
                                            },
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
                                    keepToken: Token(KEEP, "keep", null, 5, 9),
                                    rowsToken: Token(ROWS, "rows", null, 5, 14),
                                    whereToken: Token(WHERE, "where", null, 5, 19),
                                    condition: ComparisonExpr {
                                        operator: Token(EQUALS, "=", null, 5, 34),
                                        left: ColumnName {
                                            token: Token(COLUMN_NAME, "'Status'", Status, 5, 25),
                                            name: "Status"
                                        },
                                        right: ParameterReference {
                                            token: Token(IDENTIFIER, "status", null, 5, 36),
                                            name: "status"
                                        }
                                    }
                                }
                            ]
                        },
                        condition: ParameterReference {
                            token: Token(IDENTIFIER, "includeNA", null, 2, 8),
                            name: "includeNA"
                        }
                    }
                ]
            },
            colonToken: Token(COLON, ":", null, 1, 54),
            name: Token(IDENTIFIER, "FilterByStatus", null, 1, 8),
            parameters: [
                dsl.parser.Parameter@2f0e140b,
                dsl.parser.Parameter@7440e464
            ]
        }
    ]
}
```

---

## testFunctionDefinitionWithDifferentIndentationSpaces

### DSL
```
define FilterByStatus(status:text, includeNA:boolean):
if includeNA:
keep rows where 'Status' = status or 'Status' = missing // this indentation is 2 spaces
otherwise:
keep rows where 'Status' = status // this indentation is 3 spaces
```

### Expected AST
```
Program {
    statements: [
        FunctionDefinition {
            colonToken: Token(COLON, ":", null, 1, 54),
            defineToken: Token(DEFINE, "define", null, 1, 1),
            leftParen: Token(LPAREN, "(", null, 1, 22),
            rightParen: Token(RPAREN, ")", null, 1, 53),
            body: Block {
                statements: [
                    IfStatement {
                        condition: ParameterReference {
                            token: Token(IDENTIFIER, "includeNA", null, 2, 6),
                            name: "includeNA"
                        },
                        ifToken: Token(IF, "if", null, 2, 3),
                        thenBlock: Block {
                            statements: [
                                KeepRowsStatement {
                                    keepToken: Token(KEEP, "keep", null, 3, 6),
                                    rowsToken: Token(ROWS, "rows", null, 3, 11),
                                    whereToken: Token(WHERE, "where", null, 3, 16),
                                    condition: LogicalExpr {
                                        operator: Token(OR, "or", null, 3, 40),
                                        right: ComparisonExpr {
                                            operator: Token(EQUALS, "=", null, 3, 52),
                                            right: MissingLiteral {
                                                token: Token(MISSING, "missing", null, 3, 54)
                                            },
                                            left: ColumnName {
                                                token: Token(COLUMN_NAME, "'Status'", Status, 3, 43),
                                                name: "Status"
                                            }
                                        },
                                        left: ComparisonExpr {
                                            operator: Token(EQUALS, "=", null, 3, 31),
                                            right: ParameterReference {
                                                token: Token(IDENTIFIER, "status", null, 3, 33),
                                                name: "status"
                                            },
                                            left: ColumnName {
                                                token: Token(COLUMN_NAME, "'Status'", Status, 3, 22),
                                                name: "Status"
                                            }
                                        }
                                    }
                                }
                            ]
                        },
                        elseIfClauses: [],
                        otherwiseToken: Token(OTHERWISE, "otherwise", null, 4, 3),
                        otherwiseBlock: Block {
                            statements: [
                                KeepRowsStatement {
                                    keepToken: Token(KEEP, "keep", null, 5, 4),
                                    rowsToken: Token(ROWS, "rows", null, 5, 9),
                                    whereToken: Token(WHERE, "where", null, 5, 14),
                                    condition: ComparisonExpr {
                                        operator: Token(EQUALS, "=", null, 5, 29),
                                        right: ParameterReference {
                                            token: Token(IDENTIFIER, "status", null, 5, 31),
                                            name: "status"
                                        },
                                        left: ColumnName {
                                            token: Token(COLUMN_NAME, "'Status'", Status, 5, 20),
                                            name: "Status"
                                        }
                                    }
                                }
                            ]
                        }
                    }
                ]
            },
            name: Token(IDENTIFIER, "FilterByStatus", null, 1, 8),
            parameters: [
                dsl.parser.Parameter@2f0e140b,
                dsl.parser.Parameter@7440e464
            ]
        }
    ]
}
```

---

## testIfWithOtherwise

### DSL
```
if mean of 'Profit' < 100000:
output scatter plot of 'Revenue' vs 'Costs' by 'Region'
otherwise:
output bar chart of 'Profit' by 'Region'
```

### Expected AST
```
Program {
    statements: [
        IfStatement {
            ifToken: Token(IF, "if", null, 1, 1),
            condition: ComparisonExpr {
                operator: Token(LESS_THAN, "<", null, 1, 21),
                left: MeanExpr {
                    meanToken: Token(MEAN, "mean", null, 1, 4),
                    ofToken: Token(OF, "of", null, 1, 9),
                    column: ColumnName {
                        token: Token(COLUMN_NAME, "'Profit'", Profit, 1, 12),
                        name: "Profit"
                    }
                },
                right: NumberLiteral {
                    num: 100000.0
                }
            },
            thenBlock: Block {
                statements: [
                    OutputStatement {
                        out: ScatterPlotExpr {
                            y: ColumnName {
                                token: Token(COLUMN_NAME, "'Costs'", Costs, 2, 41),
                                name: "Costs"
                            },
                            x: ColumnName {
                                token: Token(COLUMN_NAME, "'Revenue'", Revenue, 2, 28),
                                name: "Revenue"
                            },
                            groupBy: ColumnName {
                                token: Token(COLUMN_NAME, "'Region'", Region, 2, 52),
                                name: "Region"
                            }
                        }
                    }
                ]
            },
            elseIfClauses: [],
            otherwiseToken: Token(OTHERWISE, "otherwise", null, 3, 1),
            otherwiseBlock: Block {
                statements: [
                    OutputStatement {
                        out: BarPlotExpr {
                            x: ColumnName {
                                token: Token(COLUMN_NAME, "'Profit'", Profit, 4, 25),
                                name: "Profit"
                            },
                            groupBy: ColumnName {
                                token: Token(COLUMN_NAME, "'Region'", Region, 4, 37),
                                name: "Region"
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

## testNestedIfStatements

### DSL
```
if mode of 'Region' = "BC":
output summary of 'Revenue'
drop rows where 'Region' = "BC"
if mode of 'Region' = "Alberta":
output summary of 'Revenue'
```

### Expected AST
```
Program {
    statements: [
        IfStatement {
            condition: ComparisonExpr {
                operator: Token(EQUALS, "=", null, 1, 21),
                left: ModeExpr {
                    column: ColumnName {
                        token: Token(COLUMN_NAME, "'Region'", Region, 1, 12),
                        name: "Region"
                    }
                },
                right: StringLiteral {
                    string: "BC"
                }
            },
            ifToken: Token(IF, "if", null, 1, 1),
            thenBlock: Block {
                statements: [
                    OutputStatement {
                        out: SummaryExpr {
                            columns: [
                                ColumnName {
                                    token: Token(COLUMN_NAME, "'Revenue'", Revenue, 2, 23),
                                    name: "Revenue"
                                }
                            ]
                        }
                    },
                    DropRowsStatement {
                        whereToken: Token(WHERE, "where", null, 3, 15),
                        condition: ComparisonExpr {
                            operator: Token(EQUALS, "=", null, 3, 30),
                            left: ColumnName {
                                token: Token(COLUMN_NAME, "'Region'", Region, 3, 21),
                                name: "Region"
                            },
                            right: StringLiteral {
                                string: "BC"
                            }
                        },
                        dropToken: Token(DROP, "drop", null, 3, 5),
                        rowsToken: Token(ROWS, "rows", null, 3, 10)
                    },
                    IfStatement {
                        condition: ComparisonExpr {
                            operator: Token(EQUALS, "=", null, 4, 25),
                            left: ModeExpr {
                                column: ColumnName {
                                    token: Token(COLUMN_NAME, "'Region'", Region, 4, 16),
                                    name: "Region"
                                }
                            },
                            right: StringLiteral {
                                string: "Alberta"
                            }
                        },
                        ifToken: Token(IF, "if", null, 4, 5),
                        thenBlock: Block {
                            statements: [
                                OutputStatement {
                                    out: SummaryExpr {
                                        columns: [
                                            ColumnName {
                                                token: Token(COLUMN_NAME, "'Revenue'", Revenue, 5, 27),
                                                name: "Revenue"
                                            }
                                        ]
                                    }
                                }
                            ]
                        },
                        elseIfClauses: [],
                        otherwiseToken: null,
                        otherwiseBlock: null
                    }
                ]
            },
            elseIfClauses: [],
            otherwiseToken: null,
            otherwiseBlock: null
        }
    ]
}
```

---

## testIfWithElseIfAndOtherwise

### DSL
```
if count rows >= 10000:
output summary of 'Revenue'
else if count rows >= 5000:
output summary of 'Revenue', 'Costs'
otherwise:
output summary
```

### Expected AST
```
ERROR: Compilation failed:
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_3296804147465770062/GeneratedTest_testIfWithElseIfAndOtherwise.java:65: error: cannot find symbol
                        assertEquals(1, ifStmt.getElseIfClauses().size(), "IfStatement should have exactly 1 else-if clause");
                        ^
  symbol:   method assertEquals(int,int,String)
  location: class GeneratedTest_testIfWithElseIfAndOtherwise
1 error

```

---

## testIfWithMultipleElseIfClauses

### DSL
```
if count rows >= 10000:
output summary of 'Revenue'
else if count rows >= 5000:
output summary of 'Revenue', 'Costs'
else if count rows >= 1000:
output summary of 'Profit'
otherwise:
output summary of 'Revenue'
```

### Expected AST
```
ERROR: Compilation failed:
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_2985282338315084254/GeneratedTest_testIfWithMultipleElseIfClauses.java:79: error: cannot find symbol
                        assertEquals(2, ifStmt.getElseIfClauses().size(), "IfStatement should have exactly 2 else-if clauses");
                        ^
  symbol:   method assertEquals(int,int,String)
  location: class GeneratedTest_testIfWithMultipleElseIfClauses
1 error

```

---

## testIfWithElseIfButNoOtherwise

### DSL
```
if count rows >= 10000:
output summary of 'Revenue'
else if count rows >= 5000:
output summary of 'Revenue', 'Costs'
```

### Expected AST
```
ERROR: Compilation failed:
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_3439323518382675762/GeneratedTest_testIfWithElseIfButNoOtherwise.java:50: error: cannot find symbol
                        assertEquals(1, ifStmt.getElseIfClauses().size(), "IfStatement should have exactly 1 else-if clause");
                        ^
  symbol:   method assertEquals(int,int,String)
  location: class GeneratedTest_testIfWithElseIfButNoOtherwise
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_3439323518382675762/GeneratedTest_testIfWithElseIfButNoOtherwise.java:51: error: cannot find symbol
                        assertNull(ifStmt.getOtherwiseToken(), "IfStatement should have no otherwise token");
                        ^
  symbol:   method assertNull(Token,String)
  location: class GeneratedTest_testIfWithElseIfButNoOtherwise
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_3439323518382675762/GeneratedTest_testIfWithElseIfButNoOtherwise.java:52: error: cannot find symbol
                        assertNull(ifStmt.getOtherwiseBlock(), "IfStatement should have no otherwise block");
                        ^
  symbol:   method assertNull(Block,String)
  location: class GeneratedTest_testIfWithElseIfButNoOtherwise
3 errors

```

---

## testIfWithOtherwise

### DSL
```
if mean of 'Profit' < 100000:
output scatter plot of 'Revenue' vs 'Costs' by 'Region'
otherwise:
output bar chart of 'Profit' by 'Region'
```

### Expected AST
```
Program {
    statements: [
        IfStatement {
            ifToken: Token(IF, "if", null, 1, 1),
            condition: ComparisonExpr {
                operator: Token(LESS_THAN, "<", null, 1, 21),
                left: MeanExpr {
                    meanToken: Token(MEAN, "mean", null, 1, 4),
                    ofToken: Token(OF, "of", null, 1, 9),
                    column: ColumnName {
                        token: Token(COLUMN_NAME, "'Profit'", Profit, 1, 12),
                        name: "Profit"
                    }
                },
                right: NumberLiteral {
                    num: 100000.0
                }
            },
            thenBlock: Block {
                statements: [
                    OutputStatement {
                        out: ScatterPlotExpr {
                            y: ColumnName {
                                token: Token(COLUMN_NAME, "'Costs'", Costs, 2, 41),
                                name: "Costs"
                            },
                            x: ColumnName {
                                token: Token(COLUMN_NAME, "'Revenue'", Revenue, 2, 28),
                                name: "Revenue"
                            },
                            groupBy: ColumnName {
                                token: Token(COLUMN_NAME, "'Region'", Region, 2, 52),
                                name: "Region"
                            }
                        }
                    }
                ]
            },
            elseIfClauses: [],
            otherwiseToken: Token(OTHERWISE, "otherwise", null, 3, 1),
            otherwiseBlock: Block {
                statements: [
                    OutputStatement {
                        out: BarPlotExpr {
                            x: ColumnName {
                                token: Token(COLUMN_NAME, "'Profit'", Profit, 4, 25),
                                name: "Profit"
                            },
                            groupBy: ColumnName {
                                token: Token(COLUMN_NAME, "'Region'", Region, 4, 37),
                                name: "Region"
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

## testNestedIfStatements

### DSL
```
if mode of 'Region' = "BC":
output summary of 'Revenue'
drop rows where 'Region' = "BC"
if mode of 'Region' = "Alberta":
output summary of 'Revenue'
```

### Expected AST
```
Program {
    statements: [
        IfStatement {
            condition: ComparisonExpr {
                operator: Token(EQUALS, "=", null, 1, 21),
                left: ModeExpr {
                    column: ColumnName {
                        token: Token(COLUMN_NAME, "'Region'", Region, 1, 12),
                        name: "Region"
                    }
                },
                right: StringLiteral {
                    string: "BC"
                }
            },
            ifToken: Token(IF, "if", null, 1, 1),
            thenBlock: Block {
                statements: [
                    OutputStatement {
                        out: SummaryExpr {
                            columns: [
                                ColumnName {
                                    token: Token(COLUMN_NAME, "'Revenue'", Revenue, 2, 23),
                                    name: "Revenue"
                                }
                            ]
                        }
                    },
                    DropRowsStatement {
                        whereToken: Token(WHERE, "where", null, 3, 15),
                        condition: ComparisonExpr {
                            operator: Token(EQUALS, "=", null, 3, 30),
                            left: ColumnName {
                                token: Token(COLUMN_NAME, "'Region'", Region, 3, 21),
                                name: "Region"
                            },
                            right: StringLiteral {
                                string: "BC"
                            }
                        },
                        dropToken: Token(DROP, "drop", null, 3, 5),
                        rowsToken: Token(ROWS, "rows", null, 3, 10)
                    },
                    IfStatement {
                        condition: ComparisonExpr {
                            operator: Token(EQUALS, "=", null, 4, 25),
                            left: ModeExpr {
                                column: ColumnName {
                                    token: Token(COLUMN_NAME, "'Region'", Region, 4, 16),
                                    name: "Region"
                                }
                            },
                            right: StringLiteral {
                                string: "Alberta"
                            }
                        },
                        ifToken: Token(IF, "if", null, 4, 5),
                        thenBlock: Block {
                            statements: [
                                OutputStatement {
                                    out: SummaryExpr {
                                        columns: [
                                            ColumnName {
                                                token: Token(COLUMN_NAME, "'Revenue'", Revenue, 5, 27),
                                                name: "Revenue"
                                            }
                                        ]
                                    }
                                }
                            ]
                        },
                        elseIfClauses: [],
                        otherwiseToken: null,
                        otherwiseBlock: null
                    }
                ]
            },
            elseIfClauses: [],
            otherwiseToken: null,
            otherwiseBlock: null
        }
    ]
}
```

---

## testIfWithElseIfAndOtherwise

### DSL
```
if count rows >= 10000:
output summary of 'Revenue'
else if count rows >= 5000:
output summary of 'Revenue', 'Costs'
otherwise:
output summary
```

### Expected AST
```
ERROR: Compilation failed:
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_16776683155400791690/GeneratedTest_testIfWithElseIfAndOtherwise.java:65: error: cannot find symbol
                        assertEquals(1, ifStmt.getElseIfClauses().size(), "IfStatement should have exactly 1 else-if clause");
                        ^
  symbol:   method assertEquals(int,int,String)
  location: class GeneratedTest_testIfWithElseIfAndOtherwise
1 error

```

---

## testIfWithMultipleElseIfClauses

### DSL
```
if count rows >= 10000:
output summary of 'Revenue'
else if count rows >= 5000:
output summary of 'Revenue', 'Costs'
else if count rows >= 1000:
output summary of 'Profit'
otherwise:
output summary of 'Revenue'
```

### Expected AST
```
ERROR: Compilation failed:
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_16638651274604262632/GeneratedTest_testIfWithMultipleElseIfClauses.java:79: error: cannot find symbol
                        assertEquals(2, ifStmt.getElseIfClauses().size(), "IfStatement should have exactly 2 else-if clauses");
                        ^
  symbol:   method assertEquals(int,int,String)
  location: class GeneratedTest_testIfWithMultipleElseIfClauses
1 error

```

---

## testIfWithElseIfButNoOtherwise

### DSL
```
if count rows >= 10000:
output summary of 'Revenue'
else if count rows >= 5000:
output summary of 'Revenue', 'Costs'
```

### Expected AST
```
ERROR: Compilation failed:
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_3473734324639020416/GeneratedTest_testIfWithElseIfButNoOtherwise.java:50: error: cannot find symbol
                        assertEquals(1, ifStmt.getElseIfClauses().size(), "IfStatement should have exactly 1 else-if clause");
                        ^
  symbol:   method assertEquals(int,int,String)
  location: class GeneratedTest_testIfWithElseIfButNoOtherwise
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_3473734324639020416/GeneratedTest_testIfWithElseIfButNoOtherwise.java:51: error: cannot find symbol
                        assertNull(ifStmt.getOtherwiseToken(), "IfStatement should have no otherwise token");
                        ^
  symbol:   method assertNull(Token,String)
  location: class GeneratedTest_testIfWithElseIfButNoOtherwise
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_3473734324639020416/GeneratedTest_testIfWithElseIfButNoOtherwise.java:52: error: cannot find symbol
                        assertNull(ifStmt.getOtherwiseBlock(), "IfStatement should have no otherwise block");
                        ^
  symbol:   method assertNull(Block,String)
  location: class GeneratedTest_testIfWithElseIfButNoOtherwise
3 errors

```

---

## testIfWithOtherwise

### DSL
```
if mean of 'Profit' < 100000:
output scatter plot of 'Revenue' vs 'Costs' by 'Region'
otherwise:
output bar chart of 'Profit' by 'Region'
```

### Expected AST
```
Program {
    statements: [
        IfStatement {
            ifToken: Token(IF, "if", null, 1, 1),
            condition: ComparisonExpr {
                operator: Token(LESS_THAN, "<", null, 1, 21),
                left: MeanExpr {
                    ofToken: Token(OF, "of", null, 1, 9),
                    column: ColumnName {
                        token: Token(COLUMN_NAME, "'Profit'", Profit, 1, 12),
                        name: "Profit"
                    },
                    meanToken: Token(MEAN, "mean", null, 1, 4)
                },
                right: NumberLiteral {
                    num: 100000.0
                }
            },
            thenBlock: Block {
                statements: [
                    OutputStatement {
                        out: ScatterPlotExpr {
                            y: ColumnName {
                                token: Token(COLUMN_NAME, "'Costs'", Costs, 2, 41),
                                name: "Costs"
                            },
                            x: ColumnName {
                                token: Token(COLUMN_NAME, "'Revenue'", Revenue, 2, 28),
                                name: "Revenue"
                            },
                            groupBy: ColumnName {
                                token: Token(COLUMN_NAME, "'Region'", Region, 2, 52),
                                name: "Region"
                            }
                        }
                    }
                ]
            },
            elseIfClauses: [],
            otherwiseToken: Token(OTHERWISE, "otherwise", null, 3, 1),
            otherwiseBlock: Block {
                statements: [
                    OutputStatement {
                        out: BarPlotExpr {
                            x: ColumnName {
                                token: Token(COLUMN_NAME, "'Profit'", Profit, 4, 25),
                                name: "Profit"
                            },
                            groupBy: ColumnName {
                                token: Token(COLUMN_NAME, "'Region'", Region, 4, 37),
                                name: "Region"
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

## testNestedIfStatements

### DSL
```
if mode of 'Region' = "BC":
output summary of 'Revenue'
drop rows where 'Region' = "BC"
if mode of 'Region' = "Alberta":
output summary of 'Revenue'
```

### Expected AST
```
Program {
    statements: [
        IfStatement {
            condition: ComparisonExpr {
                operator: Token(EQUALS, "=", null, 1, 21),
                left: ModeExpr {
                    column: ColumnName {
                        token: Token(COLUMN_NAME, "'Region'", Region, 1, 12),
                        name: "Region"
                    }
                },
                right: StringLiteral {
                    string: "BC"
                }
            },
            ifToken: Token(IF, "if", null, 1, 1),
            thenBlock: Block {
                statements: [
                    OutputStatement {
                        out: SummaryExpr {
                            columns: [
                                ColumnName {
                                    token: Token(COLUMN_NAME, "'Revenue'", Revenue, 2, 23),
                                    name: "Revenue"
                                }
                            ]
                        }
                    },
                    DropRowsStatement {
                        whereToken: Token(WHERE, "where", null, 3, 15),
                        condition: ComparisonExpr {
                            operator: Token(EQUALS, "=", null, 3, 30),
                            left: ColumnName {
                                token: Token(COLUMN_NAME, "'Region'", Region, 3, 21),
                                name: "Region"
                            },
                            right: StringLiteral {
                                string: "BC"
                            }
                        },
                        dropToken: Token(DROP, "drop", null, 3, 5),
                        rowsToken: Token(ROWS, "rows", null, 3, 10)
                    },
                    IfStatement {
                        condition: ComparisonExpr {
                            operator: Token(EQUALS, "=", null, 4, 25),
                            left: ModeExpr {
                                column: ColumnName {
                                    token: Token(COLUMN_NAME, "'Region'", Region, 4, 16),
                                    name: "Region"
                                }
                            },
                            right: StringLiteral {
                                string: "Alberta"
                            }
                        },
                        ifToken: Token(IF, "if", null, 4, 5),
                        thenBlock: Block {
                            statements: [
                                OutputStatement {
                                    out: SummaryExpr {
                                        columns: [
                                            ColumnName {
                                                token: Token(COLUMN_NAME, "'Revenue'", Revenue, 5, 27),
                                                name: "Revenue"
                                            }
                                        ]
                                    }
                                }
                            ]
                        },
                        elseIfClauses: [],
                        otherwiseToken: null,
                        otherwiseBlock: null
                    }
                ]
            },
            elseIfClauses: [],
            otherwiseToken: null,
            otherwiseBlock: null
        }
    ]
}
```

---

## testIfWithElseIfAndOtherwise

### DSL
```
if count rows >= 10000:
output summary of 'Revenue'
else if count rows >= 5000:
output summary of 'Revenue', 'Costs'
otherwise:
output summary
```

### Expected AST
```
ERROR: Compilation failed:
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_11823829542023662846/GeneratedTest_testIfWithElseIfAndOtherwise.java:65: error: cannot find symbol
                        assertEquals(1, ifStmt.getElseIfClauses().size(), "IfStatement should have exactly 1 else-if clause");
                        ^
  symbol:   method assertEquals(int,int,String)
  location: class GeneratedTest_testIfWithElseIfAndOtherwise
1 error

```

---

## testIfWithMultipleElseIfClauses

### DSL
```
if count rows >= 10000:
output summary of 'Revenue'
else if count rows >= 5000:
output summary of 'Revenue', 'Costs'
else if count rows >= 1000:
output summary of 'Profit'
otherwise:
output summary of 'Revenue'
```

### Expected AST
```
ERROR: Compilation failed:
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_17220199528806150524/GeneratedTest_testIfWithMultipleElseIfClauses.java:79: error: cannot find symbol
                        assertEquals(2, ifStmt.getElseIfClauses().size(), "IfStatement should have exactly 2 else-if clauses");
                        ^
  symbol:   method assertEquals(int,int,String)
  location: class GeneratedTest_testIfWithMultipleElseIfClauses
1 error

```

---

## testIfWithElseIfButNoOtherwise

### DSL
```
if count rows >= 10000:
output summary of 'Revenue'
else if count rows >= 5000:
output summary of 'Revenue', 'Costs'
```

### Expected AST
```
ERROR: Compilation failed:
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_8573156146006128176/GeneratedTest_testIfWithElseIfButNoOtherwise.java:50: error: cannot find symbol
                        assertEquals(1, ifStmt.getElseIfClauses().size(), "IfStatement should have exactly 1 else-if clause");
                        ^
  symbol:   method assertEquals(int,int,String)
  location: class GeneratedTest_testIfWithElseIfButNoOtherwise
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_8573156146006128176/GeneratedTest_testIfWithElseIfButNoOtherwise.java:51: error: cannot find symbol
                        assertNull(ifStmt.getOtherwiseToken(), "IfStatement should have no otherwise token");
                        ^
  symbol:   method assertNull(Token,String)
  location: class GeneratedTest_testIfWithElseIfButNoOtherwise
/var/folders/rl/2hr6s2q56xb0_f7t3t75kbg40000gp/T/testdocgen_8573156146006128176/GeneratedTest_testIfWithElseIfButNoOtherwise.java:52: error: cannot find symbol
                        assertNull(ifStmt.getOtherwiseBlock(), "IfStatement should have no otherwise block");
                        ^
  symbol:   method assertNull(Block,String)
  location: class GeneratedTest_testIfWithElseIfButNoOtherwise
3 errors

```

---

