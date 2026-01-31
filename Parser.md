## Parser Responsibilities

1. **Syntax Validation** - Verify the tokens follow the grammar rules of your DSL
2. **AST Construction** - Build a tree structure that represents the program

## Step-by-Step: Parsing `output summary of 'Revenue'`

The parser maintains a **current position** (index) in the token list and moves through it:

```
Tokens: [OUTPUT, SUMMARY, OF, COLUMN_NAME, NEWLINE, EOF]
         ^
         position = 0
```

### Step 1: Parse a Statement

The parser looks at the current token (`OUTPUT`) and asks: *"What kind of statement starts with OUTPUT?"*

Based on your grammar, `OUTPUT` starts an **OutputStatement**.

```
Tokens: [OUTPUT, SUMMARY, OF, COLUMN_NAME, NEWLINE, EOF]
         ^
         "I see OUTPUT, so I'm parsing an OutputStatement"
```

The parser **consumes** the `OUTPUT` token (advances position):

```
Tokens: [OUTPUT, SUMMARY, OF, COLUMN_NAME, NEWLINE, EOF]
                 ^
                 position = 1
```

### Step 2: Parse the Expression after OUTPUT

Now the parser expects an expression (what to output). It looks at `SUMMARY` and recognizes this starts a **SummaryExpr**.

```
Tokens: [OUTPUT, SUMMARY, OF, COLUMN_NAME, NEWLINE, EOF]
                 ^
                 "I see SUMMARY, so I'm parsing a SummaryExpr"
```

Consumes `SUMMARY`:

```
Tokens: [OUTPUT, SUMMARY, OF, COLUMN_NAME, NEWLINE, EOF]
                         ^
                         position = 2
```

### Step 3: Check for Optional `OF` Clause

The parser peeks at the next token. It sees `OF`, which means there's a column list coming.

```
Tokens: [OUTPUT, SUMMARY, OF, COLUMN_NAME, NEWLINE, EOF]
                         ^
                         "I see OF, so columns are specified"
```

Consumes `OF`:

```
Tokens: [OUTPUT, SUMMARY, OF, COLUMN_NAME, NEWLINE, EOF]
                             ^
                             position = 3
```

### Step 4: Parse Column List

The parser now expects one or more `COLUMN_NAME` tokens (possibly separated by `COMMA`).

```
Tokens: [OUTPUT, SUMMARY, OF, COLUMN_NAME, NEWLINE, EOF]
                             ^
                             "I expect COLUMN_NAME here"
```

It sees `COLUMN_NAME` ✓ — consumes it and adds `"Revenue"` to the columns list:

```
Tokens: [OUTPUT, SUMMARY, OF, COLUMN_NAME, NEWLINE, EOF]
                                           ^
                                           position = 4
```

### Step 5: Check for More Columns

The parser peeks ahead. Is the next token `COMMA`? 

```
Tokens: [OUTPUT, SUMMARY, OF, COLUMN_NAME, NEWLINE, EOF]
                                           ^
                                           "Is this COMMA? No, it's NEWLINE"
```

No comma, so the column list is complete.

### Step 6: End of Statement

The parser sees `NEWLINE`, which terminates the statement. Consumes it:

```
Tokens: [OUTPUT, SUMMARY, OF, COLUMN_NAME, NEWLINE, EOF]
                                                    ^
                                                    position = 5
```

### Step 7: Check for More Statements

The parser sees `EOF`. No more statements to parse. Done!

---

## What Errors Would the Parser Catch?

Here are examples of **syntax errors** the parser would detect:

| Invalid Input | List of Token| Error |
|---------------|-------------|-------|
| `output of 'Revenue'` | `[Token(OUTPUT, "output", null, 1, 1), Token(OF, "of", null, 1, 8), Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 11), Token(NEWLINE, "\n", null, 1, 20), Token(EOF, "", null, 2, 1)]` | "Expected expression after 'output', got 'of'" |
| `output summary of` | `[Token(OUTPUT, "output", null, 1, 1), Token(SUMMARY, "summary", null, 1, 8), Token(OF, "of", null, 1, 16), Token(NEWLINE, "\n", null, 1, 18), Token(EOF, "", null, 2, 1)]` | "Expected column name after 'of', got EOF" |
| `output summary of 123` | `[Token(OUTPUT, "output", null, 1, 1), Token(SUMMARY, "summary", null, 1, 8), Token(OF, "of", null, 1, 16), Token(NUMBER_LITERAL, "123", 123, 1, 19), Token(NEWLINE, "\n", null, 1, 22), Token(EOF, "", null, 2, 1)]` | "Expected column name, got NUMBER_LITERAL" |
| `output summary of Revenue` | `[Token(OUTPUT, "output", null, 1, 1), Token(SUMMARY, "summary", null, 1, 8), Token(OF, "of", null, 1, 16), Token(IDENTIFIER, "Revenue", null, 1, 19), Token(NEWLINE, "\n", null, 1, 26), Token(EOF, "", null, 2, 1)]` | "Expected column name, got IDENTIFIER" |
| `summary of 'Revenue'` | `[Token(SUMMARY, "summary", null, 1, 1), Token(OF, "of", null, 1, 9), Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 12), Token(NEWLINE, "\n", null, 1, 21), Token(EOF, "", null, 2, 1)]` | "Unexpected token 'summary' at start of statement" |
| `output summary of 'A' 'B'` | `[Token(OUTPUT, "output", null, 1, 1), Token(SUMMARY, "summary", null, 1, 8), Token(OF, "of", null, 1, 16), Token(COLUMN_NAME, "'A'", "A", 1, 19), Token(COLUMN_NAME, "'B'", "B", 1, 23), Token(NEWLINE, "\n", null, 1, 26), Token(EOF, "", null, 2, 1)]` | "Expected COMMA between column names" |

## What are some valid inputs?
| Valid Input | List of Tokens | Result |
|-------------|----------------|--------|
| `output mean of 'Revenue'` | `[Token(OUTPUT, "output", null, 1, 1), Token(MEAN, "mean", null, 1, 8), Token(OF, "of", null, 1, 13), Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 16), Token(NEWLINE, "\n", null, 1, 25), Token(EOF, "", null, 2, 1)]` | Valid SyntaxTree |
| `output histogram of 'Revenue'` | `[Token(OUTPUT, "output", null, 1, 1), Token(HISTOGRAM, "histogram", null, 1, 8), Token(OF, "of", null, 1, 18), Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 21), Token(NEWLINE, "\n", null, 1, 30), Token(EOF, "", null, 2, 1)]` | Valid SyntaxTree |
| `keep rows where 'Category' = "Electronics"` | `[Token(KEEP, "keep", null, 1, 1), Token(ROWS, "rows", null, 1, 6), Token(WHERE, "where", null, 1, 11), Token(COLUMN_NAME, "'Category'", "Category", 1, 17), Token(EQUALS, "=", null, 1, 28), Token(STRING_LITERAL, "\"Electronics\"", "Electronics", 1, 30), Token(NEWLINE, "\n", null, 1, 43), Token(EOF, "", null, 2, 1)]` | Valid SyntaxTree |
| `new column 'Profit' as 'Revenue' - 'Costs'` | `[Token(NEW, "new", null, 1, 1), Token(COLUMN, "column", null, 1, 5), Token(COLUMN_NAME, "'Profit'", "Profit", 1, 12), Token(AS, "as", null, 1, 21), Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 24), Token(MINUS, "-", null, 1, 34), Token(COLUMN_NAME, "'Costs'", "Costs", 1, 36), Token(NEWLINE, "\n", null, 1, 43), Token(EOF, "", null, 2, 1)]` | Valid SyntaxTree |
| `output summary of 'Revenue', 'Costs'` | `[Token(OUTPUT, "output", null, 1, 1), Token(SUMMARY, "summary", null, 1, 8), Token(OF, "of", null, 1, 16), Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 19), Token(COMMA, ",", null, 1, 28), Token(COLUMN_NAME, "'Costs'", "Costs", 1, 30), Token(NEWLINE, "\n", null, 1, 37), Token(EOF, "", null, 2, 1)]` | Valid SyntaxTree |

---

## Syntactically Correct but Semantically Incorrect Examples (see next section)

| Input | List of Tokens | Parser Result | Semantic Error |
|-------|----------------|---------------|----------------|
| `output mean of 'Region'` | `[Token(OUTPUT, "output", null, 1, 1), Token(MEAN, "mean", null, 1, 8), Token(OF, "of", null, 1, 13), Token(COLUMN_NAME, "'Region'", "Region", 1, 16), Token(NEWLINE, "\n", null, 1, 24), Token(EOF, "", null, 2, 1)]` | Valid SyntaxTree | **Type error**: Cannot compute mean of text column 'Region' (contains values like "BC", "Alberta") |
| `output summary of 'Profits'` | `[Token(OUTPUT, "output", null, 1, 1), Token(SUMMARY, "summary", null, 1, 8), Token(OF, "of", null, 1, 16), Token(COLUMN_NAME, "'Profits'", "Profits", 1, 19), Token(NEWLINE, "\n", null, 1, 28), Token(EOF, "", null, 2, 1)]` | Valid SyntaxTree | **Undefined column**: Column 'Profits' does not exist (typo for 'Profit') |
| `new column 'Combined' as 'Region' * 'Category'` | `[Token(NEW, "new", null, 1, 1), Token(COLUMN, "column", null, 1, 5), Token(COLUMN_NAME, "'Combined'", "Combined", 1, 12), Token(AS, "as", null, 1, 23), Token(COLUMN_NAME, "'Region'", "Region", 1, 26), Token(MULTIPLY, "*", null, 1, 35), Token(COLUMN_NAME, "'Category'", "Category", 1, 37), Token(NEWLINE, "\n", null, 1, 47), Token(EOF, "", null, 2, 1)]` | Valid SyntaxTree | **Invalid operation**: Cannot multiply two text columns ('Region' and 'Category') |

## Summary

| Phase | Input | Output | Errors Caught |
|-------|-------|--------|---------------|
| **Tokenizer** | Raw string | `List<Token>` | Invalid characters, malformed literals |
| **Parser** | `List<Token>` | `SyntaxTree` (AST) | Grammar violations, unexpected tokens |
| **AST Converter** (later) | `SyntaxTree` | Validated AST | Type errors, undefined columns, invalid operations |

The parser is essentially a **state machine** that walks through tokens left-to-right, building tree nodes as it recognizes valid grammatical patterns.

## SyntaxTree
A valid syntax tree tree is created if there are no syntax errors. 

```bash
output mean of 'Revenue'
```

List<Token>: 
[
  Token(OUTPUT, "output", null, 1, 1),
  Token(MEAN, "mean", null, 1, 8),
  Token(OF, "of", null, 1, 13),
  Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 16),
  Token(NEWLINE, "\n", null, 1, 25),
  Token(EOF, "", null, 2, 1)
]

Expected output– SyntaxTree:
Program {
   statements: [
       OutputStatement {
           outputToken: Token(OUTPUT, "output", null, 1, 1),
           expression: MeanExpr {
               meanToken: Token(MEAN, "mean", null, 1, 8),
               ofToken: Token(OF, "of", null, 1, 13),  // nullable if no "of" clause
               columns: [
                   ColumnName {
                       name: "Revenue",
                       token: Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 16)
                   }
               ]
           }
       }
   ]
}

## What should the AST Converter do?

It needs to "walk" the SyntaxTree and check a few things:

Does this column name exist in the dataset?
Is this column the right type for this operation?
Is this operation valid for these operand types?

## How would the AST Converter handle `output mean of 'Region'`?

The Parser produces this valid SyntaxTree:

```
Program {
    statements: [
        OutputStatement {
            outputToken: Token(OUTPUT, "output", null, 1, 1),
            expression: MeanExpr {
                meanToken: Token(MEAN, "mean", null, 1, 8),
                ofToken: Token(OF, "of", null, 1, 13),
                column: ColumnName {
                    name: "Region",
                    token: Token(COLUMN_NAME, "'Region'", "Region", 1, 16)
                }
            }
        }
    ]
}
```

The AST Converter then walks the tree:

1. **Visit `OutputStatement`** → recurse into `expression`
2. **Visit `MeanExpr`** → this is a numeric operation, so check the column type
3. **Visit `ColumnName`** → look up `"Region"` in the dataset (idk tbh maybe just check the type of this column's first row lol)
4. **Check column type** → first row shows `Region` is type `TEXT` (values like "BC", "Alberta")
5. **Type mismatch detected** → `mean` requires a `NUMERIC` column, but got `TEXT`

**Result:** Throw semantic error with the token's location info:

```
Type error at line 1, column 16: Cannot compute mean of text column 'Region'
```

The token stored in `ColumnName` provides the exact line and column for the error message.

---

## For Andrea mostly: Prompt to generate unit test data 
Based on this DSL: ______
Generate the List<Token> that the Tokenizer would have created. 

Here is an example: 
output summary of 'Revenue'
List<Token>: 
[
  Token(OUTPUT, "output", null, 1, 1),
  Token(SUMMARY, "summary", null, 1, 8),
  Token(OF, "of", null, 1, 16),
  Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 19),
  Token(NEWLINE, "\n", null, 1, 28),
  Token(EOF, "", null, 2, 1)
]
