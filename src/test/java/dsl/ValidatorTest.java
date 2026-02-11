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

        Validator v = new Validator(tree);
        try {
            ValidatedAST result = v.validate();
            assertEquals(result.getProgram().getStatements(), tree.getStatements());
        } catch (ValidateException error) {
            fail(error.getMessage());
        }
    }


}
