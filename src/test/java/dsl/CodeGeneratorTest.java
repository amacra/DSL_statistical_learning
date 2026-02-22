package dsl;

import dsl.parser.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CodeGeneratorTest {

    private static final String TEST_DATA_PATH = "testData/data.csv";
    // Below needs to be used whenever the code generator is called, since it adds "output/uploads/"
    private static final String TEST_DATA_PRODUCTION_PATH = "output/uploads/testData/data.csv";

    private List<Statement> statements;
    private Program program;
    private CodeGenerator generator;

    @BeforeEach
    public void setup() {
        statements = new ArrayList<>();
        program = new Program(statements, 1, 1);
        generator = new CodeGenerator();
    }

    @Test
    public void testLoadStatementMissing() {
        statements.add(new RenameStatement(false, null, null, 0, 0));
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> generator.generate(program));
        assertEquals("First statement must be a load statement", exception.getMessage());
    }

    @Test
    public void testGenerateWithNoStatements() {
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> generator.generate(program));
        assertEquals("Program must contain at least one statement", exception.getMessage());
    }

    @Test
    public void testGenerateWithNullProgram() {
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> generator.generate(null));
        assertEquals("Program must contain at least one statement", exception.getMessage());
    }

    @Test
    public void testLoadStatementMissingPath() throws Exception {
        LoadStatement load = new LoadStatement(null, 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(load));
        assertEquals("Load statement requires a file path", exception.getMessage());
    }

    @Test
    public void testLoadStatementFileNotFound() throws Exception {
        LoadStatement load = new LoadStatement(new StringLiteral("testData/missing.csv", 1, 1), 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(load));
        assertEquals("Load statement file not found: output/uploads/testData/missing.csv", exception.getMessage());
    }

    @Test
    public void testUseColumnsEmptyList() throws Exception {
        UseColumnsStatement use = new UseColumnsStatement(List.of(), 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(use));
        assertEquals("Use columns statement requires at least one column", exception.getMessage());
    }

    @Test
    public void testUseColumnsInvalidName() throws Exception {
        ColumnName invalid = new ColumnName(null, null, 1, 1);
        UseColumnsStatement use = new UseColumnsStatement(List.of(invalid), 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(use));
        assertEquals("Use columns statement requires a valid column name", exception.getMessage());
    }

    @Test
    public void testDropColumnsEmptyList() throws Exception {
        DropColumnsStatement drop = new DropColumnsStatement(List.of(), 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(drop));
        assertEquals("Drop columns statement requires at least one column", exception.getMessage());
    }
    
        @Test
    public void testDropColumnsInvalidName() throws Exception {
        ColumnName invalid = new ColumnName(null, null, 1, 1);
        DropColumnsStatement drop = new DropColumnsStatement(List.of(invalid), 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(drop));
        assertEquals("Drop columns statement requires a valid column name", exception.getMessage());
    }

    @Test
    public void testKeepRowsMissingCondition() throws Exception {
        Token keepToken = token(TokenType.KEEP, "keep", 1, 1);
        Token rowsToken = token(TokenType.ROWS, "rows", 1, 6);
        Token whereToken = token(TokenType.WHERE, "where", 1, 11);
        KeepRowsStatement keep = new KeepRowsStatement(keepToken, rowsToken, whereToken, null, 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(keep));
        assertEquals("Keep rows statement requires a condition", exception.getMessage());
    }

    @Test
    public void testDropRowsMissingCondition() throws Exception {
        Token dropToken = token(TokenType.DROP, "drop", 1, 1);
        Token rowsToken = token(TokenType.ROWS, "rows", 1, 6);
        Token whereToken = token(TokenType.WHERE, "where", 1, 11);
        DropRowsStatement drop = new DropRowsStatement(dropToken, rowsToken, whereToken, null, 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(drop));
        assertEquals("Drop rows statement requires a condition", exception.getMessage());
    }

    @Test
    public void testNewColumnMissingExpression() throws Exception {
        ColumnName name = column("Profit", 1, 12);
        NewColumnStatement stmt = new NewColumnStatement(name, null, 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(stmt));
        assertEquals("New column statement requires a name and expression", exception.getMessage());
    }

    @Test
    public void testNewColumnMissingName() throws Exception {
        NewColumnStatement stmt = new NewColumnStatement(null, numberLiteral(10, 1, 1), 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(stmt));
        assertEquals("New column statement requires a name and expression", exception.getMessage());
    }

    @Test
    public void testNewColumnInvalidNameType() throws Exception {
        NewColumnStatement stmt = new NewColumnStatement(stringLiteral("Profit", 1, 1), numberLiteral(10, 1, 10), 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(stmt));
        assertEquals("New column statement requires a name and expression", exception.getMessage());
    }

    @Test
    public void testNewColumnBlankName() throws Exception {
        NewColumnStatement stmt = new NewColumnStatement(column(" ", 1, 1), numberLiteral(10, 1, 10), 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(stmt));
        assertEquals("New column statement requires a name and expression", exception.getMessage());
    }

    @Test
    public void testSortMissingSpecs() throws Exception {
        SortStatement sort = new SortStatement(List.of(), 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(sort));
        assertEquals("Sort statement requires at least one sort spec", exception.getMessage());
    }

    @Test
    public void testOutputMissingExpression() throws Exception {
        OutputStatement output = new OutputStatement(null, 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(output));
        assertEquals("Output statement requires an expression", exception.getMessage());
    }

    @Test
    public void testIfMissingBlocks() throws Exception {
        ColumnName revenue = column("Revenue", 1, 12);
        Token meanToken = token(TokenType.MEAN, "mean", 1, 4);
        Token ofToken = token(TokenType.OF, "of", 1, 9);
        MeanExpr meanExpr = new MeanExpr(meanToken, ofToken, revenue, 1, 4);
        NumberLiteral threshold = new NumberLiteral(150, 1, 20);
        Token greaterToken = token(TokenType.GREATER_THAN, ">", 1, 21);
        ComparisonExpr condition = new ComparisonExpr(meanExpr, greaterToken, threshold, 1, 4);
        Token ifToken = token(TokenType.IF, "if", 1, 1);
        IfStatement ifStmt = new IfStatement(ifToken, condition, null, List.of(), null, null, 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(ifStmt));
        assertEquals("If statement requires a then block", exception.getMessage());
    }

    @Test
    public void testFunctionDefinitionMissingBody() throws Exception {
        Token defineToken = token(TokenType.DEFINE, "define", 1, 1);
        Token nameToken = token(TokenType.IDENTIFIER, "Report", 1, 8);
        Token leftParen = token(TokenType.LPAREN, "(", 1, 14);
        Token rightParen = token(TokenType.RPAREN, ")", 1, 20);
        Token colonToken = token(TokenType.COLON, ":", 1, 21);
        FunctionDefinition fn = new FunctionDefinition(defineToken, nameToken, leftParen, List.of(), rightParen, colonToken, null, 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(fn));
        assertEquals("Function definition requires a body", exception.getMessage());
    }

    @Test
    public void testFunctionCallMissingArguments() throws Exception {
        FunctionCall call = new FunctionCall("Report", null, null, 1, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(call));
        assertEquals("Function call requires an argument list", exception.getMessage());
    }

    @Test
    public void testGenerateLoadHappyPath() {
        LoadStatement load = new LoadStatement(stringLiteral(TEST_DATA_PATH, 1, 6), 1, 1);
        statements.add(load);

        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n";

        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testGenerateLoadAndUseColumnsHappyPath() {
        LoadStatement load = new LoadStatement(stringLiteral(TEST_DATA_PATH, 1, 6), 1, 1);
        ColumnName revenue = column("Revenue", 2, 1);
        ColumnName profit = column("Profit", 2, 10);
        UseColumnsStatement use = new UseColumnsStatement(List.of(revenue, profit), 2, 1);
        statements.add(load);
        statements.add(use);

        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% select(Revenue, Profit)\n";

        assertEquals(expected, generator.generate(program));
    }

    /** Start Tests Generated by GitHub Copilot on [2026-02-06] (user-authored basics, assistant-expanded variants) */

    @Test
    public void testAppendStatementNull() throws Exception {
        assertDoesNotThrow(() -> invokeAppendStatement(null));
    }

    @Test
    public void testAppendStatementUnsupportedType() throws Exception {
        Statement unknown = new Statement(1, 1) {};
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> invokeAppendStatement(unknown));
        assertEquals("Unsupported statement type: " + unknown.getClass().getName(), exception.getMessage());
    }

    @Test
    public void testUserLoadExample() throws Exception {
        Program program = programWithLoad(TEST_DATA_PATH);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserUseColumnsExample() throws Exception {
        UseColumnsStatement use = new UseColumnsStatement(List.of(column("Region", 2, 1), column("Revenue", 2, 10)), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, use);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% select(Region, Revenue)\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserUseColumnsMultiExample() throws Exception {
                UseColumnsStatement use = new UseColumnsStatement(List.of(column("storeid", 2, 1), column("Revenue", 2, 12), column("Costs", 2, 22)), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, use);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "data <- data %>% select(storeid, Revenue, Costs)\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserDropColumnsExample() throws Exception {
                DropColumnsStatement drop = new DropColumnsStatement(List.of(column("Costs", 2, 1)), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, drop);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "data <- data %>% select(-Costs)\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserKeepRowsExample() throws Exception {
        KeepRowsStatement keep = new KeepRowsStatement(token(TokenType.KEEP, "keep", 2, 1), token(TokenType.ROWS, "rows", 2, 6), token(TokenType.WHERE, "where", 2, 11),
                comparison(column("Category", 2, 20), TokenType.EQUALS, stringLiteral("Electronics", 2, 32)), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, keep);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% filter(Category == \"Electronics\")\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserKeepRowsAndExample() throws Exception {
        KeepRowsStatement keep = new KeepRowsStatement(token(TokenType.KEEP, "keep", 2, 1), token(TokenType.ROWS, "rows", 2, 6), token(TokenType.WHERE, "where", 2, 11),
                logical(
                        comparison(column("Region", 2, 20), TokenType.EQUALS, stringLiteral("BC", 2, 30)),
                        TokenType.AND,
                        comparison(column("Price", 2, 40), TokenType.LESS_THAN, numberLiteral(20, 2, 50))),
                2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, keep);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% filter(Region == \"BC\" & Price < 20)\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserKeepRowsColumnCompareExample() throws Exception {
        KeepRowsStatement keep = new KeepRowsStatement(token(TokenType.KEEP, "keep", 2, 1), token(TokenType.ROWS, "rows", 2, 6), token(TokenType.WHERE, "where", 2, 11),
                comparison(column("Forecast", 2, 20), TokenType.EQUALS, column("Actual", 2, 35)), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, keep);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% filter(Forecast == Actual)\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserKeepRowsMeanExample() throws Exception {
        KeepRowsStatement keep = new KeepRowsStatement(token(TokenType.KEEP, "keep", 2, 1), token(TokenType.ROWS, "rows", 2, 6), token(TokenType.WHERE, "where", 2, 11),
                comparison(column("Profit", 2, 20), TokenType.GREATER_THAN, meanExpr(column("Profit", 2, 40))), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, keep);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% filter(Profit > mean(pull(data, Profit)))\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserDropRowsComplexExample() throws Exception {
        DropRowsStatement drop = new DropRowsStatement(token(TokenType.DROP, "drop", 2, 1), token(TokenType.ROWS, "rows", 2, 6), token(TokenType.WHERE, "where", 2, 11),
                logical(
                        logical(
                                comparison(column("Region", 2, 20), TokenType.EQUALS, stringLiteral("BC", 2, 30)),
                                TokenType.AND,
                                comparison(column("Price", 2, 40), TokenType.LESS_THAN, numberLiteral(20, 2, 50))),
                        TokenType.OR,
                        comparison(column("Region", 2, 60), TokenType.EQUALS, stringLiteral("Alberta", 2, 72))),
                2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, drop);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% filter(!((Region == \"BC\" & Price < 20) | Region == \"Alberta\"))\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserDropRowsMissingExample() throws Exception {
        DropRowsStatement drop = new DropRowsStatement(token(TokenType.DROP, "drop", 2, 1), token(TokenType.ROWS, "rows", 2, 6), token(TokenType.WHERE, "where", 2, 11),
                comparison(column("Region", 2, 20), TokenType.EQUALS, missingLiteral(2, 30)), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, drop);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% filter(!is.na(Region))\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserDropRowsMissingNotEqualsExample() throws Exception {
        DropRowsStatement drop = new DropRowsStatement(token(TokenType.DROP, "drop", 2, 1), token(TokenType.ROWS, "rows", 2, 6), token(TokenType.WHERE, "where", 2, 11),
                comparison(column("Region", 2, 20), TokenType.NOT_EQUALS, missingLiteral(2, 30)), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, drop);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% filter(is.na(Region))\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserKeepRowsBooleanLiteralExample() throws Exception {
        KeepRowsStatement keep = new KeepRowsStatement(token(TokenType.KEEP, "keep", 2, 1), token(TokenType.ROWS, "rows", 2, 6), token(TokenType.WHERE, "where", 2, 11),
                booleanLiteral(true, 2, 20), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, keep);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% filter(TRUE)\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserKeepRowsNestedLogicalExample() throws Exception {
        KeepRowsStatement keep = new KeepRowsStatement(token(TokenType.KEEP, "keep", 2, 1), token(TokenType.ROWS, "rows", 2, 6), token(TokenType.WHERE, "where", 2, 11),
                logical(
                        logical(
                                comparison(column("Region", 2, 20), TokenType.EQUALS, stringLiteral("BC", 2, 30)),
                                TokenType.AND,
                                comparison(column("Price", 2, 40), TokenType.GREATER_THAN, numberLiteral(20, 2, 50))),
                        TokenType.OR,
                        comparison(column("Category", 2, 60), TokenType.EQUALS, stringLiteral("Electronics", 2, 75))),
                2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, keep);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% filter((Region == \"BC\" & Price > 20) | Category == \"Electronics\")\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserKeepRowsDecimalNumberExample() throws Exception {
        KeepRowsStatement keep = new KeepRowsStatement(token(TokenType.KEEP, "keep", 2, 1), token(TokenType.ROWS, "rows", 2, 6), token(TokenType.WHERE, "where", 2, 11),
                comparison(column("Price", 2, 20), TokenType.GREATER_THAN, numberLiteral(2.5f, 2, 30)), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, keep);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% filter(Price > 2.5)\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserKeepRowsParameterReferenceExample() throws Exception {
        KeepRowsStatement keep = new KeepRowsStatement(token(TokenType.KEEP, "keep", 2, 1), token(TokenType.ROWS, "rows", 2, 6), token(TokenType.WHERE, "where", 2, 11),
                comparison(column("Status", 2, 20), TokenType.EQUALS, paramRef("status", 2, 30)), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, keep);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% filter(Status == status)\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserKeepRowsMissingLeftExample() throws Exception {
        KeepRowsStatement keep = new KeepRowsStatement(token(TokenType.KEEP, "keep", 2, 1), token(TokenType.ROWS, "rows", 2, 6), token(TokenType.WHERE, "where", 2, 11),
                comparison(missingLiteral(2, 20), TokenType.EQUALS, column("Region", 2, 30)), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, keep);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% filter(is.na(Region))\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserKeepRowsInvalidConditionType() throws Exception {
        Expression invalid = new Expression(2, 1) {};
        KeepRowsStatement keep = new KeepRowsStatement(token(TokenType.KEEP, "keep", 2, 1), token(TokenType.ROWS, "rows", 2, 6), token(TokenType.WHERE, "where", 2, 11),
                invalid, 2, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(keep));
        assertEquals("Unsupported expression type: " + invalid.getClass().getName(), exception.getMessage());
    }

    @Test
    public void testUserNewColumnArithmeticExample() throws Exception {
        NewColumnStatement stmt = new NewColumnStatement(column("Profit", 2, 1),
                arithmetic(column("Revenue", 2, 15), TokenType.MINUS, column("Costs", 2, 30)), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, stmt);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% mutate(Profit = Revenue - Costs)\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserNewColumnScaleExample() throws Exception {
        NewColumnStatement stmt = new NewColumnStatement(column("Revenue", 2, 1),
                arithmetic(column("Revenue", 2, 18), TokenType.MULTIPLY, numberLiteral(10, 2, 30)), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, stmt);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% mutate(Revenue = Revenue * 10)\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserNewColumnBooleanExample() throws Exception {
        NewColumnStatement stmt = new NewColumnStatement(column("correct_forecast", 2, 1),
                comparison(column("Forecast", 2, 25), TokenType.EQUALS, column("Actual", 2, 40)), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, stmt);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% mutate(correct_forecast = Forecast == Actual)\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserNewColumnLogicalExample() throws Exception {
        NewColumnStatement stmt = new NewColumnStatement(column("is_low", 2, 1),
                logical(
                        comparison(column("Revenue", 2, 20), TokenType.LESS_THAN, column("Costs", 2, 35)),
                        TokenType.AND,
                        comparison(column("Costs", 2, 45), TokenType.GREATER_THAN, numberLiteral(0, 2, 55))),
                2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, stmt);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% mutate(is_low = (Revenue < Costs & Costs > 0))\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserNewColumnMeanExample() throws Exception {
        NewColumnStatement stmt = new NewColumnStatement(column("AvgProfit", 2, 1),
                meanExpr(column("Profit", 2, 15)), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, stmt);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% mutate(AvgProfit = mean(pull(data, Profit)))\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserRenameSingleExample() throws Exception {
                RenameStatement rename = new RenameStatement(false, List.of(column("Revenue", 2, 1)), List.of(column("Sales", 2, 20)), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, rename);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "data <- data %>% rename(Sales = Revenue)\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserRenameMultipleExample() throws Exception {
                RenameStatement rename = new RenameStatement(false, List.of(column("Revenue", 2, 1), column("Costs", 2, 12)), List.of(column("Sales", 2, 25), column("Expenses", 2, 35)), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, rename);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "data <- data %>% rename(Sales = Revenue, Expenses = Costs)\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserRenameAllToExample() throws Exception {
                RenameStatement rename = new RenameStatement(true, null, List.of(column("Province", 2, 1), column("Sales", 2, 12), column("Expenses", 2, 20)), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, rename);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "data <- data %>% setNames(c(\"Province\", \"Sales\", \"Expenses\"))\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserRenameAllExample() throws Exception {
                RenameStatement rename = new RenameStatement(true, null, null, 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, rename);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "data <- data %>% rename_with(~ tolower(gsub(\" \", \"_\", .x)))\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testRenameMissingNames() throws Exception {
        RenameStatement rename = new RenameStatement(false, null, null, 2, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(rename));
        assertEquals("Rename statement requires old and new column names", exception.getMessage());
    }

    @Test
    public void testRenameMismatchedNames() throws Exception {
        RenameStatement rename = new RenameStatement(false, List.of(column("Revenue", 2, 1)),
                List.of(column("Sales", 2, 12), column("Expenses", 2, 20)), 2, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(rename));
        assertEquals("Rename statement requires the same number of old and new column names", exception.getMessage());
    }

    @Test
    public void testRenameInvalidName() throws Exception {
        ColumnName invalid = new ColumnName(null, null, 2, 1);
        RenameStatement rename = new RenameStatement(false, List.of(invalid), List.of(column("Sales", 2, 12)), 2, 1);
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> invokeAppendStatement(rename));
        assertEquals("Rename statement requires valid column names", exception.getMessage());
    }

    @Test
    public void testUserSortDefaultExample() throws Exception {
                SortStatement sort = new SortStatement(List.of(sortSpec(column("Revenue", 2, 1), true)), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, sort);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "data <- data %>% arrange(Revenue)\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserSortDescendingExample() throws Exception {
                SortStatement sort = new SortStatement(List.of(sortSpec(column("Revenue", 2, 1), false)), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, sort);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "data <- data %>% arrange(desc(Revenue))\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserSortMultiExample() throws Exception {
                SortStatement sort = new SortStatement(List.of(sortSpec(column("Region", 2, 1), true), sortSpec(column("Revenue", 2, 15), false)), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, sort);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "data <- data %>% arrange(Region, desc(Revenue))\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserStatisticMeanExample() throws Exception {
                OutputStatement output = new OutputStatement(meanExpr(column("Revenue", 2, 1)), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- mean(pull(data, Revenue))\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserCountRowsNoConditionExample() throws Exception {
                OutputStatement output = new OutputStatement(new CountRowsExpr(null, 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- nrow(data)\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserCountColumnsExample() throws Exception {
                OutputStatement output = new OutputStatement(new CountColumnsExpr(2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- ncol(data)\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserMedianExample() throws Exception {
                OutputStatement output = new OutputStatement(new MedianExpr(column("Revenue", 2, 1), 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- median(pull(data, Revenue))\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserModeExample() throws Exception {
                OutputStatement output = new OutputStatement(new ModeExpr(column("Region", 2, 1), 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- mode(pull(data, Region))\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserStandardDeviationExample() throws Exception {
                OutputStatement output = new OutputStatement(new SdExpr(column("Revenue", 2, 1), 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- sd(pull(data, Revenue))\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserCountRowsWhereExample() throws Exception {
                OutputStatement output = new OutputStatement(new CountRowsExpr(comparison(column("Region", 2, 1), TokenType.EQUALS, stringLiteral("BC", 2, 12)), 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- nrow(data %>% filter(Region == \"BC\"))\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserSummaryColumnsExample() throws Exception {
                OutputStatement output = new OutputStatement(new SummaryExpr(List.of(column("Revenue", 2, 1)), 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "{ .tmp_out <- summary(data %>% select(Revenue) %>% mutate(across(where(is.character), as.factor))); attr(.tmp_out, \"output_type\") <- \"summary\"; outputs[[length(outputs) + 1]] <- .tmp_out }\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserSummaryMultipleExample() throws Exception {
                OutputStatement output = new OutputStatement(new SummaryExpr(List.of(column("Revenue", 2, 1), column("Costs", 2, 12)), 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "{ .tmp_out <- summary(data %>% select(Revenue, Costs) %>% mutate(across(where(is.character), as.factor))); attr(.tmp_out, \"output_type\") <- \"summary\"; outputs[[length(outputs) + 1]] <- .tmp_out }\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserSummaryAllExample() throws Exception {
                OutputStatement output = new OutputStatement(new SummaryExpr(null, 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "{ .tmp_out <- summary(data %>% mutate(across(where(is.character), as.factor))); attr(.tmp_out, \"output_type\") <- \"summary\"; outputs[[length(outputs) + 1]] <- .tmp_out }\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserScatterPlotExample() throws Exception {
                OutputStatement output = new OutputStatement(new ScatterPlotExpr(column("Revenue", 2, 1), column("Costs", 2, 12), null, 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- ggplot(data, aes(x = Revenue, y = Costs)) + geom_point()\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserScatterPlotByExample() throws Exception {
                OutputStatement output = new OutputStatement(new ScatterPlotExpr(column("Revenue", 2, 1), column("Costs", 2, 12), column("Region", 2, 25), 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- ggplot(data, aes(x = Revenue, y = Costs, color = Region)) + geom_point()\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserBarChartExample() throws Exception {
                OutputStatement output = new OutputStatement(new BarPlotExpr(column("Region", 2, 1), null, 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- ggplot(data, aes(x = Region)) + geom_bar()\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserBarChartByExample() throws Exception {
                OutputStatement output = new OutputStatement(new BarPlotExpr(column("Revenue", 2, 1), column("Region", 2, 15), 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- ggplot(data, aes(x = Region, y = Revenue, fill = Region)) + geom_bar(stat = \"identity\")\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserHistogramExample() throws Exception {
                OutputStatement output = new OutputStatement(new HistogramExpr(column("Revenue", 2, 1), 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, output);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- ggplot(data, aes(x = Revenue)) + geom_histogram()\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserIfOtherwiseExample() throws Exception {
        Expression meanProfit = meanExpr(column("Profit", 2, 1));
        Expression meanProfitLess = comparison(meanProfit, TokenType.LESS_THAN, numberLiteral(100000, 2, 15));
        Block thenBlock = block(new OutputStatement(new ScatterPlotExpr(column("Revenue", 3, 1), column("Costs", 3, 12), column("Region", 3, 25), 3, 1), 3, 1));
        Block otherwiseBlock = block(new OutputStatement(new BarPlotExpr(column("Profit", 4, 1), column("Region", 4, 15), 4, 1), 4, 1));
        IfStatement ifStmt = new IfStatement(token(TokenType.IF, "if", 2, 1), meanProfitLess, thenBlock, List.of(), token(TokenType.OTHERWISE, "otherwise", 4, 1), otherwiseBlock, 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, ifStmt);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "if (mean(pull(data, Profit)) < 100000) {\n" +
            "  outputs[[length(outputs) + 1]] <- ggplot(data, aes(x = Revenue, y = Costs, color = Region)) + geom_point()\n" +
            "} else {\n" +
            "  outputs[[length(outputs) + 1]] <- ggplot(data, aes(x = Region, y = Profit, fill = Region)) + geom_bar(stat = \"identity\")\n" +
            "}\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserNestedIfExample() throws Exception {
        Expression modeRegionIsBC = comparison(new ModeExpr(column("Region", 2, 1), 2, 1), TokenType.EQUALS, stringLiteral("BC", 2, 15));
        Block nestedThen = block(new OutputStatement(new SummaryExpr(List.of(column("Revenue", 3, 1)), 3, 1), 3, 1),
                new DropRowsStatement(token(TokenType.DROP, "drop", 4, 1), token(TokenType.ROWS, "rows", 4, 6), token(TokenType.WHERE, "where", 4, 11),
                        comparison(column("Region", 4, 20), TokenType.EQUALS, stringLiteral("BC", 4, 30)), 4, 1));
        Expression modeRegionIsAlberta = comparison(new ModeExpr(column("Region", 5, 1), 5, 1), TokenType.EQUALS, stringLiteral("Alberta", 5, 20));
        Block innerThen = block(new OutputStatement(new SummaryExpr(List.of(column("Revenue", 6, 1)), 6, 1), 6, 1));
        nestedThen.getStatements().add(new IfStatement(token(TokenType.IF, "if", 5, 1), modeRegionIsAlberta, innerThen, List.of(), null, null, 5, 1));
        IfStatement ifStmt = new IfStatement(token(TokenType.IF, "if", 2, 1), modeRegionIsBC, nestedThen, List.of(), null, null, 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, ifStmt);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "if (mode(pull(data, Region)) == \"BC\") {\n" +
            "  { .tmp_out <- summary(data %>% select(Revenue) %>% mutate(across(where(is.character), as.factor))); attr(.tmp_out, \"output_type\") <- \"summary\"; outputs[[length(outputs) + 1]] <- .tmp_out }\n" +
            "  data <- data %>% filter(Region != \"BC\")\n" +
            "  if (mode(pull(data, Region)) == \"Alberta\") {\n" +
            "    { .tmp_out <- summary(data %>% select(Revenue) %>% mutate(across(where(is.character), as.factor))); attr(.tmp_out, \"output_type\") <- \"summary\"; outputs[[length(outputs) + 1]] <- .tmp_out }\n" +
            "  }\n" +
            "}\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserElseIfOtherwiseExample() throws Exception {
        Expression countRowsGte10000 = comparison(new CountRowsExpr(null, 2, 1), TokenType.GREATER_EQUAL, numberLiteral(10000, 2, 15));
        Block countThen = block(new OutputStatement(new SummaryExpr(List.of(column("Revenue", 3, 1)), 3, 1), 3, 1));
        Expression countRowsGte5000 = comparison(new CountRowsExpr(null, 4, 1), TokenType.GREATER_EQUAL, numberLiteral(5000, 4, 15));
        Block elseIfThen = block(new OutputStatement(new SummaryExpr(List.of(column("Revenue", 5, 1), column("Costs", 5, 12)), 5, 1), 5, 1));
        ElseIfClause elseIf = new ElseIfClause(countRowsGte5000, elseIfThen, 4, 1);
        Block otherwiseSummary = block(new OutputStatement(new SummaryExpr(null, 6, 1), 6, 1));
        IfStatement ifStmt = new IfStatement(token(TokenType.IF, "if", 2, 1), countRowsGte10000, countThen, List.of(elseIf), token(TokenType.OTHERWISE, "otherwise", 6, 1), otherwiseSummary, 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, ifStmt);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "if (nrow(data) >= 10000) {\n" +
            "  { .tmp_out <- summary(data %>% select(Revenue) %>% mutate(across(where(is.character), as.factor))); attr(.tmp_out, \"output_type\") <- \"summary\"; outputs[[length(outputs) + 1]] <- .tmp_out }\n" +
            "} else if (nrow(data) >= 5000) {\n" +
            "  { .tmp_out <- summary(data %>% select(Revenue, Costs) %>% mutate(across(where(is.character), as.factor))); attr(.tmp_out, \"output_type\") <- \"summary\"; outputs[[length(outputs) + 1]] <- .tmp_out }\n" +
            "} else {\n" +
            "  { .tmp_out <- summary(data %>% mutate(across(where(is.character), as.factor))); attr(.tmp_out, \"output_type\") <- \"summary\"; outputs[[length(outputs) + 1]] <- .tmp_out }\n" +
            "}\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserFunctionDefinitionCleanColumnAndScale() throws Exception {
        Parameter colParam = parameter("col", TokenType.COLUMN, 2, 1);
        Parameter factorParam = parameter("factor", TokenType.NUMBER_LITERAL, 2, 10);
        Block cleanBody = block(
                new DropRowsStatement(token(TokenType.DROP, "drop", 3, 1), token(TokenType.ROWS, "rows", 3, 6), token(TokenType.WHERE, "where", 3, 11),
                        comparison(paramRef("col", 3, 20), TokenType.EQUALS, missingLiteral(3, 30)), 3, 1),
            new NewColumnStatement(paramRef("col", 4, 1), arithmetic(paramRef("col", 4, 10), TokenType.MULTIPLY, paramRef("factor", 4, 20)), 4, 1));
        FunctionDefinition cleanColumnAndScale = new FunctionDefinition(token(TokenType.DEFINE, "define", 2, 1), token(TokenType.IDENTIFIER, "CleanColumnAndScale", 2, 8), token(TokenType.LPAREN, "(", 2, 28),
                List.of(colParam, factorParam), token(TokenType.RPAREN, ")", 2, 40), token(TokenType.COLON, ":", 2, 41), cleanBody, 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, cleanColumnAndScale);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "CleanColumnAndScale <- function(col, factor) {\n" +
            "  data <- data %>% filter(!is.na(!!sym(col)))\n" +
            "  data <- data %>% mutate(!!sym(col) := !!sym(col) * factor)\n" +
            "}\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserFunctionDefinitionCreateSalesReport() throws Exception {
        Block createSalesBody = block(
                new FunctionCall("CleanColumnAndScale", List.of(argument(null, new ColumnLiteral("Revenue", 3, 1), 3, 1), argument(null, numberLiteral(10, 3, 15), 3, 1)), null, 3, 1),
                new DropRowsStatement(token(TokenType.DROP, "drop", 4, 1), token(TokenType.ROWS, "rows", 4, 6), token(TokenType.WHERE, "where", 4, 11),
                        comparison(column("Costs", 4, 20), TokenType.EQUALS, missingLiteral(4, 30)), 4, 1),
                new NewColumnStatement(column("Profit", 5, 1), arithmetic(column("Revenue", 5, 15), TokenType.MINUS, column("Costs", 5, 25)), 5, 1),
                new NewColumnStatement(column("Margin", 6, 1), arithmetic(column("Profit", 6, 15), TokenType.DIVIDE, column("Revenue", 6, 25)), 6, 1));
        FunctionDefinition createSalesReport = new FunctionDefinition(token(TokenType.DEFINE, "define", 2, 1), token(TokenType.IDENTIFIER, "CreateSalesReport", 2, 8), token(TokenType.LPAREN, "(", 2, 26),
                List.of(), token(TokenType.RPAREN, ")", 2, 27), token(TokenType.COLON, ":", 2, 28), createSalesBody, 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, createSalesReport);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "CreateSalesReport <- function() {\n" +
            "  CleanColumnAndScale(\"Revenue\", 10)\n" +
            "  data <- data %>% filter(!is.na(Costs))\n" +
            "  data <- data %>% mutate(Profit = Revenue - Costs)\n" +
            "  data <- data %>% mutate(Margin = Profit / Revenue)\n" +
            "}\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserFunctionDefinitionFilterByStatus() throws Exception {
        Parameter statusParam = parameter("status", TokenType.STRING_LITERAL, 2, 1);
        Parameter includeNAParam = parameter("includeNA", TokenType.BOOLEAN_LITERAL, 2, 15);
        Block filterThen = block(new KeepRowsStatement(token(TokenType.KEEP, "keep", 3, 1), token(TokenType.ROWS, "rows", 3, 6), token(TokenType.WHERE, "where", 3, 11),
                logical(
                        comparison(column("Status", 3, 20), TokenType.EQUALS, paramRef("status", 3, 30)),
                        TokenType.OR,
                        comparison(column("Status", 3, 45), TokenType.EQUALS, missingLiteral(3, 55))), 3, 1));
        Block filterOtherwise = block(new KeepRowsStatement(token(TokenType.KEEP, "keep", 4, 1), token(TokenType.ROWS, "rows", 4, 6), token(TokenType.WHERE, "where", 4, 11),
                comparison(column("Status", 4, 20), TokenType.EQUALS, paramRef("status", 4, 30)), 4, 1));
        FunctionDefinition filterByStatus = new FunctionDefinition(token(TokenType.DEFINE, "define", 2, 1), token(TokenType.IDENTIFIER, "FilterByStatus", 2, 8), token(TokenType.LPAREN, "(", 2, 22),
                List.of(statusParam, includeNAParam), token(TokenType.RPAREN, ")", 2, 45), token(TokenType.COLON, ":", 2, 46),
                new Block(List.of(new IfStatement(token(TokenType.IF, "if", 3, 1), paramRef("includeNA", 3, 4), filterThen, List.of(), token(TokenType.OTHERWISE, "otherwise", 4, 1), filterOtherwise, 3, 1)), 3, 1), 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, filterByStatus);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "FilterByStatus <- function(status, includeNA) {\n" +
            "  if (includeNA) {\n" +
            "    data <<- data %>% filter(Status == status | is.na(Status))\n" +
            "  } else {\n" +
            "    data <<- data %>% filter(Status == status)\n" +
            "  }\n" +
            "}\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserFunctionDefinitionCategorizeByThreshold() throws Exception {
        Parameter categoryParam = parameter("category", TokenType.STRING_LITERAL, 2, 1);
        Parameter thresholdParam = parameter("threshold", TokenType.NUMBER_LITERAL, 2, 15);
        Block categorizeBody = block(
                new KeepRowsStatement(token(TokenType.KEEP, "keep", 3, 1), token(TokenType.ROWS, "rows", 3, 6), token(TokenType.WHERE, "where", 3, 11),
                        comparison(column("Category", 3, 20), TokenType.EQUALS, paramRef("category", 3, 32)), 3, 1),
                new NewColumnStatement(column("AboveThreshold", 4, 1), comparison(column("Value", 4, 22), TokenType.GREATER_THAN, paramRef("threshold", 4, 35)), 4, 1));
        FunctionDefinition categorizeByThreshold = new FunctionDefinition(token(TokenType.DEFINE, "define", 2, 1), token(TokenType.IDENTIFIER, "CategorizeByThreshold", 2, 8), token(TokenType.LPAREN, "(", 2, 29),
                List.of(categoryParam, thresholdParam), token(TokenType.RPAREN, ")", 2, 52), token(TokenType.COLON, ":", 2, 53), categorizeBody, 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, categorizeByThreshold);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "CategorizeByThreshold <- function(category, threshold) {\n" +
            "  data <<- data %>% filter(Category == category)\n" +
            "  data <- data %>% mutate(AboveThreshold = Value > threshold)\n" +
            "}\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserFunctionDefinitionPrepareRegionData() throws Exception {
        Parameter regionParam = parameter("region", TokenType.STRING_LITERAL, 2, 1);
        Parameter minSalesParam = parameter("minSales", TokenType.NUMBER_LITERAL, 2, 15);
        Parameter removeOutliersParam = parameter("removeOutliers", TokenType.BOOLEAN_LITERAL, 2, 30);
        Block prepareBody = block(
                new KeepRowsStatement(token(TokenType.KEEP, "keep", 3, 1), token(TokenType.ROWS, "rows", 3, 6), token(TokenType.WHERE, "where", 3, 11),
                        comparison(column("Region", 3, 20), TokenType.EQUALS, paramRef("region", 3, 30)), 3, 1),
                new DropRowsStatement(token(TokenType.DROP, "drop", 4, 1), token(TokenType.ROWS, "rows", 4, 6), token(TokenType.WHERE, "where", 4, 11),
                        comparison(column("Sales", 4, 20), TokenType.LESS_THAN, paramRef("minSales", 4, 35)), 4, 1),
                new IfStatement(token(TokenType.IF, "if", 5, 1), comparison(paramRef("removeOutliers", 5, 4), TokenType.EQUALS, booleanLiteral(true, 5, 20)),
                        block(new DropRowsStatement(token(TokenType.DROP, "drop", 6, 1), token(TokenType.ROWS, "rows", 6, 6), token(TokenType.WHERE, "where", 6, 11),
                                comparison(column("Sales", 6, 20), TokenType.GREATER_THAN, numberLiteral(1000000, 6, 35)), 6, 1)),
                        List.of(), null, null, 5, 1),
                new NewColumnStatement(column("SalesNormalized", 7, 1), arithmetic(column("Sales", 7, 25), TokenType.DIVIDE, numberLiteral(1000, 7, 35)), 7, 1));
        FunctionDefinition prepareRegionData = new FunctionDefinition(token(TokenType.DEFINE, "define", 2, 1), token(TokenType.IDENTIFIER, "PrepareRegionData", 2, 8), token(TokenType.LPAREN, "(", 2, 25),
                List.of(regionParam, minSalesParam, removeOutliersParam), token(TokenType.RPAREN, ")", 2, 58), token(TokenType.COLON, ":", 2, 59), prepareBody, 2, 1);
        Program program = programWithLoad(TEST_DATA_PATH, prepareRegionData);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "PrepareRegionData <- function(region, minSales, removeOutliers) {\n" +
            "  data <<- data %>% filter(Region == region)\n" +
            "  data <- data %>% filter(Sales >= minSales)\n" +
            "  if (removeOutliers == TRUE) {\n" +
            "    data <- data %>% filter(Sales <= 1000000)\n" +
            "  }\n" +
            "  data <- data %>% mutate(SalesNormalized = Sales / 1000)\n" +
            "}\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserFunctionCallExample() throws Exception {
                FunctionCall call = new FunctionCall("CreateSalesReport", List.of(), null, 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, call);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "CreateSalesReport()\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserOutputTextExample() throws Exception {
                OutputStatement outputText = new OutputStatement(stringLiteral("Mean Revenue", 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, outputText);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- \"Mean Revenue\"\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserOutputMeanExample() throws Exception {
                OutputStatement outputMean = new OutputStatement(meanExpr(column("Revenue", 2, 1)), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, outputMean);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- mean(pull(data, Revenue))\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserOutputQuestionExample() throws Exception {
                OutputStatement outputQuestion = new OutputStatement(stringLiteral("Average Net Profit?", 2, 1), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, outputQuestion);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- \"Average Net Profit?\"\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testUserOutputComparisonExample() throws Exception {
                OutputStatement outputComparison = new OutputStatement(comparison(meanExpr(column("Revenue", 2, 1)), TokenType.GREATER_THAN, meanExpr(column("Costs", 2, 20))), 2, 1);
                Program program = programWithLoad(TEST_DATA_PATH, outputComparison);
            String expected = "library(tidyverse)\noutputs <- list()\n" +
                "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
                "outputs[[length(outputs) + 1]] <- mean(pull(data, Revenue)) > mean(pull(data, Costs))\n";
                assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testEndToEndTransformAndOutputExample() throws Exception {
        LoadStatement load = new LoadStatement(stringLiteral(TEST_DATA_PATH, 1, 1), 1, 1);
        UseColumnsStatement use = new UseColumnsStatement(List.of(column("Region", 2, 1), column("Revenue", 2, 12), column("Costs", 2, 22)), 2, 1);
        KeepRowsStatement keep = new KeepRowsStatement(token(TokenType.KEEP, "keep", 3, 1), token(TokenType.ROWS, "rows", 3, 6), token(TokenType.WHERE, "where", 3, 11),
                comparison(column("Region", 3, 20), TokenType.EQUALS, stringLiteral("BC", 3, 30)), 3, 1);
        NewColumnStatement newCol = new NewColumnStatement(column("Profit", 4, 1),
                arithmetic(column("Revenue", 4, 15), TokenType.MINUS, column("Costs", 4, 28)), 4, 1);
        RenameStatement rename = new RenameStatement(false, List.of(column("Profit", 5, 1)), List.of(column("NetProfit", 5, 15)), 5, 1);
        SortStatement sort = new SortStatement(List.of(sortSpec(column("NetProfit", 6, 1), false)), 6, 1);
        OutputStatement output = new OutputStatement(new SummaryExpr(List.of(column("NetProfit", 7, 1)), 7, 1), 7, 1);

        Program program = new Program(List.of(load, use, keep, newCol, rename, sort, output), 1, 1);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "data <- data %>% select(Region, Revenue, Costs)\n" +
            "data <- data %>% filter(Region == \"BC\")\n" +
            "data <- data %>% mutate(Profit = Revenue - Costs)\n" +
            "data <- data %>% rename(NetProfit = Profit)\n" +
            "data <- data %>% arrange(desc(NetProfit))\n" +
            "{ .tmp_out <- summary(data %>% select(NetProfit) %>% mutate(across(where(is.character), as.factor))); attr(.tmp_out, \"output_type\") <- \"summary\"; outputs[[length(outputs) + 1]] <- .tmp_out }\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testEndToEndIfOutputThenMoreOutputExample() throws Exception {
        LoadStatement load = new LoadStatement(stringLiteral(TEST_DATA_PATH, 1, 1), 1, 1);
        OutputStatement first = new OutputStatement(meanExpr(column("Revenue", 2, 1)), 2, 1);
        IfStatement ifStmt = new IfStatement(token(TokenType.IF, "if", 3, 1),
                comparison(meanExpr(column("Revenue", 3, 4)), TokenType.GREATER_THAN, meanExpr(column("Costs", 3, 20))),
                block(new OutputStatement(new SummaryExpr(List.of(column("Revenue", 4, 1)), 4, 1), 4, 1)),
                List.of(), null, null, 3, 1);
        OutputStatement last = new OutputStatement(stringLiteral("Done", 5, 1), 5, 1);

        Program program = new Program(List.of(load, first, ifStmt, last), 1, 1);
        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "outputs[[length(outputs) + 1]] <- mean(pull(data, Revenue))\n" +
            "if (mean(pull(data, Revenue)) > mean(pull(data, Costs))) {\n" +
            "  { .tmp_out <- summary(data %>% select(Revenue) %>% mutate(across(where(is.character), as.factor))); attr(.tmp_out, \"output_type\") <- \"summary\"; outputs[[length(outputs) + 1]] <- .tmp_out }\n" +
            "}\n" +
            "outputs[[length(outputs) + 1]] <- \"Done\"\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testFunctionFilterRegionWithOutput() throws Exception {
        // Test case 16: function that filters and outputs summary
        // load "data.csv"
        // define FilterRegion(region:text):
        //     keep rows where 'Region' = region
        //     output summary of 'Revenue'
        // FilterRegion("BC")
        Parameter regionParam = parameter("region", TokenType.STRING_LITERAL, 2, 1);
        Block funcBody = block(
                new KeepRowsStatement(token(TokenType.KEEP, "keep", 3, 1), token(TokenType.ROWS, "rows", 3, 6), token(TokenType.WHERE, "where", 3, 11),
                        comparison(column("Region", 3, 20), TokenType.EQUALS, paramRef("region", 3, 30)), 3, 1),
                new OutputStatement(new SummaryExpr(List.of(column("Revenue", 4, 1)), 4, 1), 4, 1));
        FunctionDefinition filterRegion = new FunctionDefinition(token(TokenType.DEFINE, "define", 2, 1), token(TokenType.IDENTIFIER, "FilterRegion", 2, 8), token(TokenType.LPAREN, "(", 2, 20),
                List.of(regionParam), token(TokenType.RPAREN, ")", 2, 35), token(TokenType.COLON, ":", 2, 36), funcBody, 2, 1);
        FunctionCall call = new FunctionCall("FilterRegion", List.of(argument(null, stringLiteral("BC", 5, 15), 5, 15)), null, 5, 1);
        Program program = programWithLoad(TEST_DATA_PATH, filterRegion, call);

        String expected = "library(tidyverse)\noutputs <- list()\n" +
            "data <- read.csv(\"" + TEST_DATA_PRODUCTION_PATH + "\", stringsAsFactors = FALSE)\n" +
            "FilterRegion <- function(region) {\n" +
            "  data <<- data %>% filter(Region == region)\n" +
            "  { .tmp_out <<- summary(data %>% select(Revenue) %>% mutate(across(where(is.character), as.factor))); attr(.tmp_out, \"output_type\") <<- \"summary\"; outputs[[length(outputs) + 1]] <<- .tmp_out }\n" +
            "}\n" +
            "FilterRegion(\"BC\")\n";
        assertEquals(expected, generator.generate(program));
    }

    @Test
    public void testIntegrationFilterRegionFromDsl() throws Exception {
        // Integration test: full pipeline from DSL text to generated R code
        String dsl = "load \"" + TEST_DATA_PATH + "\"\n" +
                "define FilterRegion(region:text):\n" +
                "    keep rows where 'Region' = region\n" +
                "    output summary of 'Revenue'\n" +
                "FilterRegion(\"BC\")\n";

        // Step 1: Tokenize + Parse
        SyntaxTree tree = DslParseService.parseToTree(dsl);
        assertNotNull(tree, "Parser should return a SyntaxTree");
        assertEquals(3, tree.getStatements().size(), "Should have 3 statements: load, function def, function call");

        // Step 2: Validate
        Validator v = new Validator(tree);
        ValidatedAST validAST = v.validate();
        assertNotNull(validAST, "Validation should succeed");
        Program validatedProgram = validAST.getProgram();

        // Step 3: Generate R code
        String rCode = generator.generate(validatedProgram);

        assertTrue(rCode.contains("FilterRegion <- function(region)"), "Should define the function");
        assertTrue(rCode.contains("data <<- data %>% filter(Region == region)"), "Should filter with <<- inside function");
        assertTrue(rCode.contains("{ .tmp_out <<- summary(data %>% select(Revenue) %>% mutate(across(where(is.character), as.factor))); attr(.tmp_out, \"output_type\") <<- \"summary\"; outputs[[length(outputs) + 1]] <<- .tmp_out }"), "Should output with <<- inside function");
        assertTrue(rCode.contains("FilterRegion(\"BC\")"), "Should call the function");
    }

    @Test
    public void testIntegrationKeepRowsSimple() throws Exception {
        // Integration test for simple keep rows (no function) - test case 3
        String dsl = "load \"" + TEST_DATA_PATH + "\"\n" +
                "keep rows where 'Region' = \"BC\"\n" +
                "output summary of 'Revenue'\n";

        SyntaxTree tree = DslParseService.parseToTree(dsl);
        assertNotNull(tree, "Parser should return a SyntaxTree");

        Validator v = new Validator(tree);
        ValidatedAST validAST = v.validate();
        assertNotNull(validAST, "Validation should succeed");

        String rCode = generator.generate(validAST.getProgram());
        assertTrue(rCode.contains("data <- data %>% filter(Region == \"BC\")"), "Should filter for BC");
        assertTrue(rCode.contains("{ .tmp_out <- summary(data %>% select(Revenue) %>% mutate(across(where(is.character), as.factor))); attr(.tmp_out, \"output_type\") <- \"summary\"; outputs[[length(outputs) + 1]] <- .tmp_out }"), "Should output summary");
    }

    private void invokeAppendStatement(Statement stmt) throws Exception {
        Method method = CodeGenerator.class.getDeclaredMethod("appendStatement", StringBuilder.class, Statement.class, String.class);
        method.setAccessible(true);
        try {
            method.invoke(generator, new StringBuilder(), stmt, "");
        } catch (InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            throw ex;
        }
    }

    private Token token(TokenType type, String lexeme, int line, int col) {
        return new Token(type, lexeme, null, line, col);
    }

    private ColumnName column(String name, int line, int col) {
        Token colToken = new Token(TokenType.COLUMN_NAME, "'" + name + "'", name, line, col);
        return new ColumnName(name, colToken, line, col);
    }

    private StringLiteral stringLiteral(String value, int line, int col) {
        return new StringLiteral(value, line, col);
    }

    private NumberLiteral numberLiteral(float value, int line, int col) {
        return new NumberLiteral(value, line, col);
    }

    private BooleanLiteral booleanLiteral(boolean value, int line, int col) {
        return new BooleanLiteral(value, line, col);
    }

    private MissingLiteral missingLiteral(int line, int col) {
        return new MissingLiteral(token(TokenType.MISSING, "missing", line, col), line, col);
    }

    private ArithmeticExpr arithmetic(Expression left, TokenType operator, Expression right) {
        return new ArithmeticExpr(left, token(operator, operator.name().toLowerCase(), left.getLine(), left.getCol()), right, left.getLine(), left.getCol());
    }

    private ComparisonExpr comparison(Expression left, TokenType operator, Expression right) {
        return new ComparisonExpr(left, token(operator, operator.name().toLowerCase(), left.getLine(), left.getCol()), right, left.getLine(), left.getCol());
    }

    private LogicalExpr logical(Expression left, TokenType operator, Expression right) {
        return new LogicalExpr(left, token(operator, operator.name().toLowerCase(), left.getLine(), left.getCol()), right, left.getLine(), left.getCol());
    }

    private MeanExpr meanExpr(ColumnName column) {
        return new MeanExpr(token(TokenType.MEAN, "mean", column.getLine(), column.getCol()), token(TokenType.OF, "of", column.getLine(), column.getCol() + 5), column, column.getLine(), column.getCol());
    }

    private SortSpec sortSpec(ColumnName column, boolean ascending) {
        return new SortSpec(column, ascending, column.getLine(), column.getCol());
    }

    private Parameter parameter(String name, TokenType type, int line, int col) {
        return new Parameter(token(TokenType.IDENTIFIER, name, line, col), token(TokenType.COLON, ":", line, col + 1), token(type, type.name().toLowerCase(), line, col + 2), line, col);
    }

    private Argument argument(String name, Literal value, int line, int col) {
        return new Argument(name, value, line, col);
    }

    private ParameterReference paramRef(String name, int line, int col) {
        return new ParameterReference(name, token(TokenType.IDENTIFIER, name, line, col), line, col);
    }

    private Block block(Statement... statements) {
        List<Statement> list = new ArrayList<>();
        for (Statement stmt : statements) {
            list.add(stmt);
        }
        return new Block(list, statements.length > 0 ? statements[0].getLine() : 1, statements.length > 0 ? statements[0].getCol() : 1);
    }

    private Program programWithLoad(String loadPath, Statement... statements) {
        if ("data.csv".equals(loadPath)) {
            loadPath = TEST_DATA_PATH;
        }
        List<Statement> list = new ArrayList<>();
        list.add(new LoadStatement(stringLiteral(loadPath, 1, 1), 1, 1));
        list.addAll(List.of(statements));
        return new Program(list, 1, 1);
    }
    
    /** End Tests Generated by GitHub Copilot on [2026-02-06]*/

}