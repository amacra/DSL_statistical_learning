package dsl;

import dsl.parser.*;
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
    void noSuchColumn() {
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

    @Test
    void multiplyNonNumeric() {
        ColumnName combined = new ColumnName("Combined", 1, 12);
        ColumnName region = new ColumnName("Region", 1, 25);
        ColumnName category = new ColumnName("Category", 1, 36);
        ArithmeticExpr mult = new ArithmeticExpr(region, NumOperator.MULTIPLY, category, 1, 25);
        NewColumnStatement ncs = new NewColumnStatement(combined, mult, 1, 1);
        List<Statement> statements = new ArrayList<>();
        statements.add(ncs);
        Program p = new Program(statements, 0, 0);
        Validator v = new Validator(p);
        try {
            ValidatedAST result = v.validate();
            fail("Should have thrown error");
        } catch (ValidateException error) {
            assertEquals("Multiplying requires 2 numeric columns, found 'Region' on line 1 col 25", error.getMessage());
        }

    }


}
