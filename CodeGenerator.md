# Code Generator Implementation Plan

This document outlines the implementation plan for the Code Generator component, responsible for converting the AST (Abstract Syntax Tree) into executable R code snippets. The Code Generator takes the parsed AST from the AST Convertor and generates tidyverse-based R code for data wrangling, analysis, and visualization.

## Overview

The Code Generator is a new class that traverses the AST hierarchy defined in `AST.md` and produces R code strings. It focuses on:

- Translating DSL statements into R pipeline operations using the `%>%` operator
- Handling expressions, conditions, and control flow
- Generating output for summaries, plots, and modified CSV files
- Ensuring the generated R code is executable

## Architecture

### Main Class: CodeGenerator

Located in `src/main/java/dsl/CodeGenerator.java`

- Accepts a `Program` AST node as input
- Generates complete R script as output

**Methods:**
- `String generate(Program program)`: Main entry point
- `String generateStatement(Statement stmt)`: Dispatch to specific generators
- Individual generators for each statement type (e.g., `generateLoad`, `generateUseColumns`)

**Fields:**
- `StringBuilder rCode`: Accumulates generated code
- Constants for common R snippets (e.g., tidyverse library import)

### Statement Generators

Each AST statement type gets its own generator method, mirroring the hierarchy in `AST.md`:

- `LoadStatement` → `data <- read_csv("path")`
- `UseColumnsStatement` → `%>% select(col1, col2, ...)`
- `DropColumnsStatement` → `%>% select(-col1, -col2, ...)`
- `KeepRowsStatement` → `%>% filter(condition)`
- `DropRowsStatement` → `%>% filter(!condition)`
- `DeriveStatement` → `%>% mutate(new_col = expression)`
- `OutputStatement` → Summary statistics or plot generation
- `IfStatement` → R `if-else` blocks
- `FunctionDefinition` → R function definitions

### Output Generation

- **Summaries**: Use `summarize()` and `write_csv()` for tabular output
- **Plots**: Generate ggplot2 code with `ggsave()` for image files
- **CSV Modifications**: Write transformed data to  `output.csv` file

## Implementation Steps

1. **Create CodeGenerator class skeleton**
   - Basic structure with generate method
   - Stub methods for each statement type

2. **Implement core statements**
   - Load, select, filter, mutate operations
   - Build the main pipeline chain

3. **Add expression handling**
   - Arithmetic and comparison expressions
   - Function calls and literals

4. **Implement control flow**
   - If-else statements
   - Function definitions

5. **Add output generation**
   - Summary statistics
   - Plot generation
   - File output

6. **Error handling and validation**
   - Check for unsupported AST nodes
   - Validate generated R syntax

## Testing Strategy

### Unit Tests (CodeGeneratorTest.java)

Test individual generator methods with mock AST nodes:

- `testGenerateLoad()`: Verify read_csv generation
- `testGenerateUseColumns()`: Verify select() generation
- `testGenerateFilter()`: Verify filter() generation
- `testGenerateDerive()`: Verify mutate() generation
- `testGenerateOutput()`: Verify summary/plot code
- etc.
- Expression tests: Arithmetic, comparisons, functions

