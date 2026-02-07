package dsl;

import dsl.parser.ColumnName;
import dsl.parser.MeanExpr;
import dsl.parser.Program;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertTrue;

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
    void simpleASTGood() {
        ColumnName cn = new ColumnName("revenue", 1, 1);
        MeanExpr mean = new MeanExpr(cn, 1, 1);

    }

}
