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
| `summary of 'Revenue'` | `[Token(SUMMARY, "summary", null, 1, 1), Token(OF, "of", null, 1, 9), Token(COLUMN_NAME, "'Revenue'", "Revenue", 1, 12), Token(NEWLINE, "\n", null, 1, 21), Token(EOF, "", null, 2, 1)]` | "Unexpected token 'summary' at start of statement" |
| `output summary of 'A' 'B'` | `[Token(OUTPUT, "output", null, 1, 1), Token(SUMMARY, "summary", null, 1, 8), Token(OF, "of", null, 1, 16), Token(COLUMN_NAME, "'A'", "A", 1, 19), Token(COLUMN_NAME, "'B'", "B", 1, 23), Token(NEWLINE, "\n", null, 1, 26), Token(EOF, "", null, 2, 1)]` | "Expected COMMA between column names" |



---

## Summary

| Phase | Input | Output | Errors Caught |
|-------|-------|--------|---------------|
| **Tokenizer** | Raw string | `List<Token>` | Invalid characters, malformed literals |
| **Parser** | `List<Token>` | `SyntaxTree` (AST) | Grammar violations, unexpected tokens |
| **AST Converter** (later) | `SyntaxTree` | Validated AST | Type errors, undefined columns, invalid operations |

The parser is essentially a **state machine** that walks through tokens left-to-right, building tree nodes as it recognizes valid grammatical patterns.