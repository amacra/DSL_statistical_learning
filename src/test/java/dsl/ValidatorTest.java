package dsl;

import dsl.parser.*;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ValidatorTest {

    @Test
    void baseTestTree() {
        SyntaxTree testTree = new SyntaxTree();
        ValidatedAST ast = new ValidatedAST(testTree);
        assertTrue(ast.getProgram().getStatements().isEmpty());
    }

    @Test
    void baseTestProgram() {
        Program testProgram = new Program(new ArrayList<>(), 0, 0);
        ValidatedAST ast = new ValidatedAST(testProgram);
        assertTrue(ast.getProgram().getStatements().isEmpty());
    }

    @Test
    void makeSimpleValidatedAST() {
        ColumnName cn = new ColumnName("Revenue", 1, 1);
        MeanExpr mean = new MeanExpr(cn, 1, 8);
        OutputStatement out = new OutputStatement(mean, 1, 1);
        List<Statement> statements = new ArrayList<>();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(ls);
        statements.add(out);
        Program p = new Program(statements, 0, 0);
        ValidatedAST result = new ValidatedAST(p);
        assertEquals(result.getProgram(), p);

    }

    @Test
    void simpleASTGood() {
        ColumnName cn = new ColumnName("Revenue", 1, 1);
        MeanExpr mean = new MeanExpr(cn, 1, 8);
        OutputStatement out = new OutputStatement(mean, 1, 1);
        List<Statement> statements = new ArrayList<>();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(ls);
        statements.add(out);
        Program p = new Program(statements, 0, 0);
        ValidatedAST expected = new ValidatedAST(p);
        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            assertEquals(expected.getProgram(), result.getProgram());
        } catch (ValidateException error) {
            fail("Should not have thrown error");
        }

    }

    @Test
    void meanTextColumn() {
        ColumnName cn = new ColumnName("Region", 1, 13);
        MeanExpr mean = new MeanExpr(cn, 1, 8);
        OutputStatement out = new OutputStatement(mean, 1, 1);
        List<Statement> statements = new ArrayList<>();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(ls);
        statements.add(out);
        Program p = new Program(statements, 0, 0);
        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            fail("Should have thrown error");
        } catch (ValidateException error) {
            assertEquals("Can only find mean of numeric columns, found 'Region' on line 1 col 13", error.getMessage());
        }

    }

    @Test
    void noSuchColumnSummary() {
        ColumnName cn = new ColumnName("Profits", 1, 14);
        List<ColumnName> names = new ArrayList<>();
        names.add(cn);
        SummaryExpr summary = new SummaryExpr(names, 1, 8);
        OutputStatement out = new OutputStatement(summary, 1, 1);
        List<Statement> statements = new ArrayList<>();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(ls);
        statements.add(out);
        Program p = new Program(statements, 0, 0);
        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            fail("Should have thrown error");
        } catch (ValidateException error) {
            assertEquals("Column name 'Profits' does not exist, line 1 col 14", error.getMessage());
        }

    }

    @Nested
    class dropColumnTests {
        @Test
        void dropColumn() {
            ColumnName cn = new ColumnName("Profit", 1, 14);
            List<ColumnName> names = new ArrayList<>();
            names.add(cn);
            DropColumnsStatement drop = new DropColumnsStatement(names, 1, 8);
            List<Statement> statements = new ArrayList<>();
            LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
            statements.add(ls);
            statements.add(drop);
            Program p = new Program(statements, 0, 0);
            Validator v = new Validator(p);
            try {
                ValidatedAST result = v.validate();
                assertEquals(result.getProgram(), p);
            } catch (ValidateException error) {
                fail("Should not have thrown error");
            }

        }

        @Test
        void dropColumnList() {
            ColumnName cn1 = new ColumnName("Profit", 1, 14);
            ColumnName cn2 = new ColumnName("Revenue", 1, 23);
            ColumnName cn3 = new ColumnName("Region", 1, 32);
            List<ColumnName> names = new ArrayList<>();
            names.add(cn1);
            names.add(cn2);
            names.add(cn3);
            DropColumnsStatement drop = new DropColumnsStatement(names, 1, 8);
            List<Statement> statements = new ArrayList<>();
            LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
            statements.add(ls);
            statements.add(drop);
            Program p = new Program(statements, 0, 0);
            Validator v = new Validator(p);
            try {
                ValidatedAST result = v.validate();
                assertEquals(result.getProgram(), p);
            } catch (ValidateException error) {
                fail("Should not have thrown error");
            }

        }

        @Test
        void noSuchColumnDrop() {
            ColumnName cn = new ColumnName("Profits", 1, 14);
            List<ColumnName> names = new ArrayList<>();
            names.add(cn);
            DropColumnsStatement drop = new DropColumnsStatement(names, 1, 8);
            List<Statement> statements = new ArrayList<>();
            LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
            statements.add(ls);
            statements.add(drop);
            Program p = new Program(statements, 0, 0);
            Validator v = new Validator(p);
            try {
                ValidatedAST result = v.validate();
                fail("Should have thrown error");
            } catch (ValidateException error) {
                assertEquals("Column name 'Profits' does not exist, line 1 col 14", error.getMessage());
            }

        }

        @Test
        void noSuchColumnDropList() {
            ColumnName cn1 = new ColumnName("Profit", 1, 14);
            ColumnName cn2 = new ColumnName("Revenue", 1, 23);
            ColumnName cn3 = new ColumnName("Regon", 1, 32);
            List<ColumnName> names = new ArrayList<>();
            names.add(cn1);
            names.add(cn2);
            names.add(cn3);
            DropColumnsStatement drop = new DropColumnsStatement(names, 1, 8);
            List<Statement> statements = new ArrayList<>();
            LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
            statements.add(ls);
            statements.add(drop);
            Program p = new Program(statements, 0, 0);
            Validator v = new Validator(p);
            try {
                ValidatedAST result = v.validate();
                fail("Should have thrown error");
            } catch (ValidateException error) {
                assertEquals("Column name 'Regon' does not exist, line 1 col 32", error.getMessage());
            }

        }
    }

    @Nested
    class renameTests {
        @Test
        void renameColumn() {
            ColumnName cn1 = new ColumnName("Profit", 1, 14);
            List<ColumnName> oldNames = new ArrayList<>();
            oldNames.add(cn1);
            ColumnName cn2 = new ColumnName("Profits", 1, 14);
            List<ColumnName> newNames = new ArrayList<>();
            newNames.add(cn2);
            RenameStatement rename = new RenameStatement(false, oldNames, newNames, 1, 1);
            List<Statement> statements = new ArrayList<>();
            LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
            statements.add(ls);
            statements.add(rename);
            Program p = new Program(statements, 0, 0);
            Validator v = new Validator(p);
            try {
                ValidatedAST result = v.validate();
                assertEquals(result.getProgram(), p);
            } catch (ValidateException error) {
                fail("Should not have thrown error");
            }

        }

        @Test
        void renameColumnList() {
            ColumnName cn1 = new ColumnName("Profit", 1, 14);
            ColumnName cn2 = new ColumnName("Revenue", 1, 23);
            ColumnName cn3 = new ColumnName("Region", 1, 32);
            List<ColumnName> oldNames = new ArrayList<>();
            oldNames.add(cn1);
            oldNames.add(cn2);
            oldNames.add(cn3);
            ColumnName cn4 = new ColumnName("Profits", 1, 14);
            ColumnName cn5 = new ColumnName("Revenues", 1, 23);
            ColumnName cn6 = new ColumnName("Regions", 1, 32);
            List<ColumnName> newNames = new ArrayList<>();
            newNames.add(cn4);
            newNames.add(cn5);
            newNames.add(cn6);
            RenameStatement rename = new RenameStatement(false, oldNames, newNames, 1, 1);
            List<Statement> statements = new ArrayList<>();
            LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
            statements.add(ls);
            statements.add(rename);
            Program p = new Program(statements, 0, 0);
            Validator v = new Validator(p);
            try {
                ValidatedAST result = v.validate();
                assertEquals(result.getProgram(), p);
            } catch (ValidateException error) {
                fail("Should not have thrown error");
            }

        }

        @Test
        void noSuchColumnRename() {
            ColumnName cn1 = new ColumnName("Profits", 1, 14);
            List<ColumnName> oldNames = new ArrayList<>();
            oldNames.add(cn1);
            ColumnName cn2 = new ColumnName("Profit", 1, 19);
            List<ColumnName> newNames = new ArrayList<>();
            newNames.add(cn2);
            RenameStatement rename = new RenameStatement(false, oldNames, newNames, 1, 1);
            List<Statement> statements = new ArrayList<>();
            LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
            statements.add(ls);
            statements.add(rename);
            Program p = new Program(statements, 0, 0);
            Validator v = new Validator(p);
            try {
                ValidatedAST result = v.validate();
                fail("Should have thrown error");
            } catch (ValidateException error) {
                assertEquals("Column name 'Profits' does not exist, line 1 col 14", error.getMessage());
            }

        }

        @Test
        void noSuchColumnRenameList() {
            ColumnName cn1 = new ColumnName("Profit", 1, 14);
            ColumnName cn2 = new ColumnName("Revenue", 1, 23);
            ColumnName cn3 = new ColumnName("Regon", 1, 32);
            List<ColumnName> oldNames = new ArrayList<>();
            oldNames.add(cn1);
            oldNames.add(cn2);
            oldNames.add(cn3);
            ColumnName cn4 = new ColumnName("Profits", 1, 40);
            ColumnName cn5 = new ColumnName("Revenues", 1, 49);
            ColumnName cn6 = new ColumnName("Regions", 1, 58);
            List<ColumnName> newNames = new ArrayList<>();
            newNames.add(cn4);
            newNames.add(cn5);
            newNames.add(cn6);
            RenameStatement rename = new RenameStatement(false, oldNames, newNames, 1, 1);
            List<Statement> statements = new ArrayList<>();
            LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
            statements.add(ls);
            statements.add(rename);
            Program p = new Program(statements, 0, 0);
            Validator v = new Validator(p);
            try {
                ValidatedAST result = v.validate();
                fail("Should have thrown error");
            } catch (ValidateException error) {
                assertEquals("Column name 'Regon' does not exist, line 1 col 32", error.getMessage());
            }

        }

        @Test
        void renameNumColsMismatch() {
            ColumnName cn1 = new ColumnName("Profit", 1, 14);
            ColumnName cn2 = new ColumnName("Revenue", 1, 23);
            ColumnName cn3 = new ColumnName("Region", 1, 32);
            List<ColumnName> oldNames = new ArrayList<>();
            oldNames.add(cn1);
            oldNames.add(cn2);
            oldNames.add(cn3);
            ColumnName cn4 = new ColumnName("Profits", 1, 40);
            ColumnName cn5 = new ColumnName("Revenues", 1, 49);
            List<ColumnName> newNames = new ArrayList<>();
            newNames.add(cn4);
            newNames.add(cn5);
            RenameStatement rename = new RenameStatement(false, oldNames, newNames, 1, 1);
            List<Statement> statements = new ArrayList<>();
            LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
            statements.add(ls);
            statements.add(rename);
            Program p = new Program(statements, 0, 0);
            Validator v = new Validator(p);
            try {
                ValidatedAST result = v.validate();
                fail("Should have thrown error");
            } catch (ValidateException error) {
                assertEquals("The number of columns to rename does not match the number of provided new names, line 1 col 1", error.getMessage());
            }

        }
    }

    @Nested
    class useColumnTests {
        @Test
        void useColumn() {
            ColumnName cn = new ColumnName("Profit", 1, 14);
            List<ColumnName> names = new ArrayList<>();
            names.add(cn);
            UseColumnsStatement use = new UseColumnsStatement(names, 1, 1);
            List<Statement> statements = new ArrayList<>();
            LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
            statements.add(ls);
            statements.add(use);
            Program p = new Program(statements, 0, 0);
            Validator v = new Validator(p);
            try {
                ValidatedAST result = v.validate();
                assertEquals(result.getProgram(), p);
            } catch (ValidateException error) {
                fail("Should not have thrown error");
            }

        }

        @Test
        void useColumnList() {
            ColumnName cn1 = new ColumnName("Profit", 1, 14);
            ColumnName cn2 = new ColumnName("Revenue", 1, 23);
            ColumnName cn3 = new ColumnName("Region", 1, 32);
            List<ColumnName> names = new ArrayList<>();
            names.add(cn1);
            names.add(cn2);
            names.add(cn3);
            UseColumnsStatement use = new UseColumnsStatement(names, 1, 1);
            List<Statement> statements = new ArrayList<>();
            LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
            statements.add(ls);
            statements.add(use);
            Program p = new Program(statements, 0, 0);
            Validator v = new Validator(p);
            try {
                ValidatedAST result = v.validate();
                assertEquals(result.getProgram(), p);
            } catch (ValidateException error) {
                fail("Should not have thrown error");
            }

        }

        @Test
        void noSuchColumnUse() {
            ColumnName cn = new ColumnName("Profits", 1, 14);
            List<ColumnName> names = new ArrayList<>();
            names.add(cn);
            UseColumnsStatement use = new UseColumnsStatement(names, 1, 1);
            List<Statement> statements = new ArrayList<>();
            LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
            statements.add(ls);
            statements.add(use);
            Program p = new Program(statements, 0, 0);
            Validator v = new Validator(p);
            try {
                ValidatedAST result = v.validate();
                fail("Should have thrown error");
            } catch (ValidateException error) {
                assertEquals("Column name 'Profits' does not exist, line 1 col 14", error.getMessage());
            }

        }

        @Test
        void noSuchColumnUseList() {
            ColumnName cn1 = new ColumnName("Profit", 1, 14);
            ColumnName cn2 = new ColumnName("Revenue", 1, 23);
            ColumnName cn3 = new ColumnName("Regon", 1, 32);
            List<ColumnName> names = new ArrayList<>();
            names.add(cn1);
            names.add(cn2);
            names.add(cn3);
            UseColumnsStatement use = new UseColumnsStatement(names, 1, 1);
            List<Statement> statements = new ArrayList<>();
            LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
            statements.add(ls);
            statements.add(use);
            Program p = new Program(statements, 0, 0);
            Validator v = new Validator(p);
            try {
                ValidatedAST result = v.validate();
                fail("Should have thrown error");
            } catch (ValidateException error) {
                assertEquals("Column name 'Regon' does not exist, line 1 col 32", error.getMessage());
            }

        }
    }
    
    

    @Test
    void multiplyNonNumeric() {
        ColumnName region = new ColumnName("Region", 1, 25);
        ColumnName category = new ColumnName("Category", 1, 36);
        ArithmeticExpr mult = new ArithmeticExpr(region, NumOperator.MULTIPLY, category, 1, 25);
        OutputStatement os = new OutputStatement(mult, 1, 1);
        List<Statement> statements = new ArrayList<>();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(ls);
        statements.add(os);
        Program p = new Program(statements, 0, 0);
        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            fail("Should have thrown error");
        } catch (ValidateException error) {
            assertEquals("Expression requires 2 numeric columns, found 'Region' on line 1 col 25", error.getMessage());
        }

    }

    @Test
    void subNumeric() {
        ColumnName rev = new ColumnName("Revenue", 1, 25);
        ColumnName cost = new ColumnName("Cost", 1, 36);
        ArithmeticExpr sub = new ArithmeticExpr(rev, NumOperator.MINUS, cost, 1, 25);
        OutputStatement os = new OutputStatement(sub, 1, 1);
        List<Statement> statements = new ArrayList<>();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(ls);
        statements.add(os);
        Program p = new Program(statements, 0, 0);
        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            assertEquals(result.getProgram(), p);
        } catch (ValidateException error) {
            fail("Should not have thrown error");
        }

    }

    @Test
    void nestedArithmetic() {
        ColumnName rev = new ColumnName("Revenue", 1, 25);
        ColumnName cost = new ColumnName("Cost", 1, 36);
        ArithmeticExpr sub = new ArithmeticExpr(rev, NumOperator.MINUS, cost, 1, 25);
        NumberLiteral num = new NumberLiteral(100, 1, 10);
        ArithmeticExpr mult = new ArithmeticExpr(sub, NumOperator.MULTIPLY, num, 1, 25);
        OutputStatement os = new OutputStatement(mult, 1, 1);
        List<Statement> statements = new ArrayList<>();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(ls);
        statements.add(os);
        Program p = new Program(statements, 0, 0);
        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            assertEquals(result.getProgram(), p);
        } catch (ValidateException error) {
            fail("Should not have thrown error");
        }

    }

    @Test
    void nestedArithmeticNonNumeric() {
        ColumnName rev = new ColumnName("Revenue", 1, 25);
        ColumnName region = new ColumnName("Region", 1, 36);
        ArithmeticExpr sub = new ArithmeticExpr(rev, NumOperator.MINUS, region, 1, 25);
        NumberLiteral num = new NumberLiteral(100, 1, 10);
        ArithmeticExpr mult = new ArithmeticExpr(sub, NumOperator.MULTIPLY, num, 1, 25);
        OutputStatement os = new OutputStatement(mult, 1, 1);
        List<Statement> statements = new ArrayList<>();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(ls);
        statements.add(os);
        Program p = new Program(statements, 0, 0);
        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            fail("Should have thrown error");
        } catch (ValidateException error) {
            assertEquals("Expression requires 2 numeric columns, found 'Region' on line 1 col 36", error.getMessage());
        }
    }

    @Test
    void testScatterTree() {
        /** Start Code Generated by [Composer 1] on [2026-02-02] */
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(TokenType.OUTPUT, "output", null, 1, 1));
        tokens.add(new Token(TokenType.SCATTERPLOT, "scatter plot", null, 1, 8));
        tokens.add(new Token(TokenType.OF, "of", null, 1, 21));
        tokens.add(new Token(TokenType.COLUMN_NAME, "'Revenue'", "Revenue", 1, 24));
        tokens.add(new Token(TokenType.VS, "vs", null, 1, 34));
        tokens.add(new Token(TokenType.COLUMN_NAME, "'Cost'", "Cost", 1, 37));
        tokens.add(new Token(TokenType.NEWLINE, "\n", null, 1, 44));
        tokens.add(new Token(TokenType.EOF, "", null, 2, 1));

        SyntaxTree tree = assertDoesNotThrow(() -> {
            return new Parser(tokens).parse();
        }, "Scatter plot of column vs column should parse successfully");

        /** End Code Generated by [Composer 1] on [2026-02-02] */

        List<Statement> statements = tree.getStatements();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(0, ls);
        Program p = new Program(statements, 0, 0);

        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            assertEquals(result.getProgram().getStatements(), tree.getStatements());
        } catch (ValidateException error) {
            fail(error.getMessage());
        }
    }

    @Test
    void testNewColFuncDefTree() {
        /** Start Code Generated by [Composer 1] on [2026-02-02] */
        List<Token> tokens = new ArrayList<>();

        // Line 1: define CreateSalesReport():
        tokens.add(new Token(TokenType.DEFINE, "define", null, 1, 1));
        tokens.add(new Token(TokenType.IDENTIFIER, "CreateSalesReport", null, 1, 8));
        tokens.add(new Token(TokenType.LPAREN, "(", null, 1, 25));
        tokens.add(new Token(TokenType.RPAREN, ")", null, 1, 26));
        tokens.add(new Token(TokenType.COLON, ":", null, 1, 27));
        tokens.add(new Token(TokenType.NEWLINE, "\n", null, 1, 28));

        // Line 2:     CleanColumnAndScale('Revenue', 10)
        tokens.add(new Token(TokenType.INDENT, "    ", null, 2, 1));
        tokens.add(new Token(TokenType.IDENTIFIER, "CleanColumnAndScale", null, 2, 5));
        tokens.add(new Token(TokenType.LPAREN, "(", null, 2, 24));
        tokens.add(new Token(TokenType.COLUMN_NAME, "'Revenue'", "Revenue", 2, 25));
        tokens.add(new Token(TokenType.COMMA, ",", null, 2, 35));
        tokens.add(new Token(TokenType.NUMBER_LITERAL, "10", 10, 2, 37));
        tokens.add(new Token(TokenType.RPAREN, ")", null, 2, 39));
        tokens.add(new Token(TokenType.NEWLINE, "\n", null, 2, 40));

        // Line 3:     drop rows where 'Costs' = missing
        tokens.add(new Token(TokenType.DROP, "drop", null, 3, 5));
        tokens.add(new Token(TokenType.ROWS, "rows", null, 3, 10));
        tokens.add(new Token(TokenType.WHERE, "where", null, 3, 15));
        tokens.add(new Token(TokenType.COLUMN_NAME, "'Cost'", "Cost", 3, 21));
        tokens.add(new Token(TokenType.EQUALS, "=", null, 3, 29));
        tokens.add(new Token(TokenType.MISSING, "missing", null, 3, 31));
        tokens.add(new Token(TokenType.NEWLINE, "\n", null, 3, 38));

        // Line 4:     new column 'Profit' as 'Revenue' - 'Costs'
        tokens.add(new Token(TokenType.NEW, "new", null, 4, 5));
        tokens.add(new Token(TokenType.COLUMN, "column", null, 4, 9));
        tokens.add(new Token(TokenType.COLUMN_NAME, "'Hi'", "Hi", 4, 16));
        tokens.add(new Token(TokenType.AS, "as", null, 4, 25));
        tokens.add(new Token(TokenType.COLUMN_NAME, "'Revenue'", "Revenue", 4, 27));
        tokens.add(new Token(TokenType.MINUS, "-", null, 4, 37));
        tokens.add(new Token(TokenType.COLUMN_NAME, "'Cost'", "Cost", 4, 39));
        tokens.add(new Token(TokenType.NEWLINE, "\n", null, 4, 47));

        // Line 5:     new column 'Margin' as 'Profit' / 'Revenue'
        tokens.add(new Token(TokenType.NEW, "new", null, 5, 5));
        tokens.add(new Token(TokenType.COLUMN, "column", null, 5, 9));
        tokens.add(new Token(TokenType.COLUMN_NAME, "'Margin'", "Margin", 5, 16));
        tokens.add(new Token(TokenType.AS, "as", null, 5, 25));
        tokens.add(new Token(TokenType.COLUMN_NAME, "'Hi'", "Hi", 5, 27));
        tokens.add(new Token(TokenType.DIVIDE, "/", null, 5, 36));
        tokens.add(new Token(TokenType.COLUMN_NAME, "'Revenue'", "Revenue", 5, 38));
        tokens.add(new Token(TokenType.NEWLINE, "\n", null, 5, 48));

        // End of file
        tokens.add(new Token(TokenType.DEDENT, "", null, 6, 1));
        tokens.add(new Token(TokenType.EOF, "", null, 6, 1));
        /** End Code Generated by [Composer 1] on [2026-02-02] */

        /** Start Code Updated by [Composer 1] on [2026-02-03] */
        SyntaxTree tree = assertDoesNotThrow(() -> {
            return new Parser(tokens).parse();
        }, "CreateSalesReport function definition should parse successfully");

        /** End Code Generated by [Composer 1] on [2026-02-03] */

        List<Statement> statements = tree.getStatements();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(0, ls);
        Program p = new Program(statements, 0, 0);

        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            assertEquals(result.getProgram().getStatements(), tree.getStatements());
        } catch (ValidateException error) {
            fail(error.getMessage());
        }
    }

    @Test
    void testFuncParamIfComprLogic() {
        /** Start Code Generated by [Composer 1] on [2026-02-02] */
        List<Token> tokens = new ArrayList<>();

        // Line 1: define FilterByStatus(status:text, includeNA:boolean):
        tokens.add(new Token(TokenType.DEFINE, "define", null, 1, 1));
        tokens.add(new Token(TokenType.IDENTIFIER, "FilterByStatus", null, 1, 8));
        tokens.add(new Token(TokenType.LPAREN, "(", null, 1, 22));
        tokens.add(new Token(TokenType.IDENTIFIER, "status", null, 1, 23));
        tokens.add(new Token(TokenType.COLON, ":", null, 1, 29));
        tokens.add(new Token(TokenType.IDENTIFIER, "text", null, 1, 30));
        tokens.add(new Token(TokenType.COMMA, ",", null, 1, 34));
        tokens.add(new Token(TokenType.IDENTIFIER, "includeNA", null, 1, 36));
        tokens.add(new Token(TokenType.COLON, ":", null, 1, 45));
        tokens.add(new Token(TokenType.IDENTIFIER, "boolean", null, 1, 46));
        tokens.add(new Token(TokenType.RPAREN, ")", null, 1, 53));
        tokens.add(new Token(TokenType.COLON, ":", null, 1, 54));
        tokens.add(new Token(TokenType.NEWLINE, "\n", null, 1, 55));

        // Line 2:     if includeNA:
        tokens.add(new Token(TokenType.INDENT, "    ", null, 2, 1));
        tokens.add(new Token(TokenType.IF, "if", null, 2, 5));
        tokens.add(new Token(TokenType.IDENTIFIER, "includeNA", null, 2, 8));
        tokens.add(new Token(TokenType.COLON, ":", null, 2, 17));
        tokens.add(new Token(TokenType.NEWLINE, "\n", null, 2, 18));

        // Line 3:         keep rows where 'Status' = status or 'Status' = missing
        tokens.add(new Token(TokenType.INDENT, "        ", null, 3, 1));
        tokens.add(new Token(TokenType.KEEP, "keep", null, 3, 9));
        tokens.add(new Token(TokenType.ROWS, "rows", null, 3, 14));
        tokens.add(new Token(TokenType.WHERE, "where", null, 3, 19));
        tokens.add(new Token(TokenType.COLUMN_NAME, "'Category'", "Category", 3, 25));
        tokens.add(new Token(TokenType.EQUALS, "=", null, 3, 34));
        tokens.add(new Token(TokenType.IDENTIFIER, "status", null, 3, 36));
        tokens.add(new Token(TokenType.OR, "or", null, 3, 43));
        tokens.add(new Token(TokenType.COLUMN_NAME, "'Category'", "Category", 3, 46));
        tokens.add(new Token(TokenType.EQUALS, "=", null, 3, 55));
        tokens.add(new Token(TokenType.MISSING, "missing", null, 3, 57));
        tokens.add(new Token(TokenType.NEWLINE, "\n", null, 3, 64));

        // Line 4:     otherwise:
        tokens.add(new Token(TokenType.DEDENT, "", null, 4, 1));
        tokens.add(new Token(TokenType.OTHERWISE, "otherwise", null, 4, 5));
        tokens.add(new Token(TokenType.COLON, ":", null, 4, 14));
        tokens.add(new Token(TokenType.NEWLINE, "\n", null, 4, 15));

        // Line 5:         keep rows where 'Status' = status
        tokens.add(new Token(TokenType.INDENT, "        ", null, 5, 1));
        tokens.add(new Token(TokenType.KEEP, "keep", null, 5, 9));
        tokens.add(new Token(TokenType.ROWS, "rows", null, 5, 14));
        tokens.add(new Token(TokenType.WHERE, "where", null, 5, 19));
        tokens.add(new Token(TokenType.COLUMN_NAME, "'Category'", "Category", 5, 25));
        tokens.add(new Token(TokenType.EQUALS, "=", null, 5, 34));
        tokens.add(new Token(TokenType.IDENTIFIER, "status", null, 5, 36));
        tokens.add(new Token(TokenType.NEWLINE, "\n", null, 5, 42));

        // End of file
        tokens.add(new Token(TokenType.DEDENT, "", null, 6, 1));
        tokens.add(new Token(TokenType.DEDENT, "", null, 6, 1));
        tokens.add(new Token(TokenType.EOF, "", null, 6, 1));
        /** End Code Generated by [Composer 1] on [2026-02-02] */

        // Parse should succeed (not throw ParseException)
        /** Start Code Updated by [Composer 1] on [2026-02-03] */
        SyntaxTree tree = assertDoesNotThrow(() -> {
            return new Parser(tokens).parse();
        }, "Function definition with nested if/otherwise should parse successfully");

        /** End Code Generated by [Composer 1] on [2026-02-03] */

        List<Statement> statements = tree.getStatements();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(0, ls);
        Program p = new Program(statements, 0, 0);

        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            assertEquals(result.getProgram().getStatements(), tree.getStatements());
        } catch (ValidateException error) {
            fail(error.getMessage());
        }
    }

    @Test
    void nestedLogicComparison() {
        ColumnName rev = new ColumnName("Revenue", 1, 25);
        ColumnName cost = new ColumnName("Cost", 1, 36);
        ComparisonExpr ge = new ComparisonExpr(rev, CompOperator.GREATER_EQUAL, cost, 1, 25);
        NumberLiteral num = new NumberLiteral(100, 1, 10);
        ComparisonExpr eq = new ComparisonExpr(rev, CompOperator.EQUALS, num, 1, 25);
        LogicalExpr and = new LogicalExpr(ge, LogicalOperator.AND, eq, 1, 1);
        ColumnName cat = new ColumnName("Category", 1, 50);
        StringLiteral s = new StringLiteral("Hi", 1, 90);
        ComparisonExpr ne = new ComparisonExpr(cat, CompOperator.NOT_EQUALS, s, 1, 1);
        LogicalExpr or = new LogicalExpr(and, LogicalOperator.OR, ne, 1, 1);
        OutputStatement os = new OutputStatement(or, 1, 1);
        List<Statement> statements = new ArrayList<>();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(ls);
        statements.add(os);
        Program p = new Program(statements, 0, 0);
        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            assertEquals(result.getProgram(), p);
        } catch (ValidateException error) {
            fail(error.getMessage());
        }
    }

    @Test
    void nestedLogicComparisonInvalid() {
        ColumnName rev = new ColumnName("Revenue", 1, 25);
        ColumnName cost = new ColumnName("Cost", 1, 36);
        ComparisonExpr ge = new ComparisonExpr(rev, CompOperator.GREATER_EQUAL, cost, 1, 25);
        NumberLiteral num = new NumberLiteral(100, 1, 10);
        ComparisonExpr eq = new ComparisonExpr(rev, CompOperator.EQUALS, num, 1, 25);
        LogicalExpr and = new LogicalExpr(ge, LogicalOperator.AND, eq, 1, 1);
        ColumnName cat = new ColumnName("Category", 1, 50);
        StringLiteral s = new StringLiteral("Hi", 1, 90);
        ComparisonExpr ne = new ComparisonExpr(cost, CompOperator.NOT_EQUALS, s, 1, 1);
        LogicalExpr or = new LogicalExpr(and, LogicalOperator.OR, ne, 1, 1);
        OutputStatement os = new OutputStatement(or, 1, 1);
        List<Statement> statements = new ArrayList<>();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(ls);
        statements.add(os);
        Program p = new Program(statements, 0, 0);
        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            fail("Should have thrown error");
        } catch (ValidateException error) {
            assertEquals("Comparing a column to a string requires a non-numeric column, found 'Cost', line 1 col 36", error.getMessage());
        }
    }

    @Test
    void renameAll() {
        ColumnName cn1 = new ColumnName("Revenues", 1, 14);
        ColumnName cn2 = new ColumnName("Costs", 1, 14);
        ColumnName cn3 = new ColumnName("Profits", 1, 14);
        ColumnName cn4 = new ColumnName("Regions", 1, 14);
        ColumnName cn5 = new ColumnName("Categories", 1, 14);
        List<ColumnName> oldNames = new ArrayList<>();
        List<ColumnName> newNames = new ArrayList<>();
        newNames.add(cn1);
        newNames.add(cn2);
        newNames.add(cn3);
        newNames.add(cn4);
        newNames.add(cn5);
        RenameStatement rename = new RenameStatement(true, oldNames, newNames, 1, 8);
        List<Statement> statements = new ArrayList<>();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(ls);
        statements.add(rename);
        Program p = new Program(statements, 0, 0);
        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            assertEquals(result.getProgram(), p);
        } catch (ValidateException error) {
            fail("Should not have thrown error");
        }

    }

    @Test
    void dropColTry() {
        ColumnName cn1 = new ColumnName("Revenue", 1, 14);
        List<ColumnName> oldNames = new ArrayList<>();
        List<ColumnName> newNames = new ArrayList<>();
        oldNames.add(cn1);
        newNames.add(cn1);
        DropColumnsStatement rename = new DropColumnsStatement(oldNames,1, 8);
        UseColumnsStatement use = new UseColumnsStatement(newNames, 1, 1);
        List<Statement> statements = new ArrayList<>();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(ls);
        statements.add(rename);
        statements.add(use);
        Program p = new Program(statements, 0, 0);
        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            fail("Should have thrown error");
        } catch (ValidateException error) {
            System.out.println(error.getMessage());
            assertEquals(error.getMessage(), error.getMessage());
        }

    }

    @Test
    void ifCond() {
        ColumnName cn1 = new ColumnName("Revenue", 1, 14);
        NumberLiteral num = new NumberLiteral(10, 1, 1);
        List<ColumnName> oldNames = new ArrayList<>();
        List<ColumnName> newNames = new ArrayList<>();
        oldNames.add(cn1);
        newNames.add(cn1);
        DropColumnsStatement rename = new DropColumnsStatement(oldNames,1, 8);
        UseColumnsStatement use = new UseColumnsStatement(newNames, 1, 1);
        List<Statement> statements = new ArrayList<>();
        LoadStatement ls = new LoadStatement(new StringLiteral("src/test/testData/data.csv", 1, 1), 1, 1);
        statements.add(ls);
        statements.add(rename);
        statements.add(use);
        Program p = new Program(statements, 0, 0);
        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            fail("Should have thrown error");
        } catch (ValidateException error) {
            assertEquals(error.getMessage(), error.getMessage());
        }
    }



}
