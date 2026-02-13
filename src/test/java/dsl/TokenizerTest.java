package dsl;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TokenizerTest {

    @Nested
    class SimpleStatementTests {
        
        @Test
        public void testLoadStatement() {
            // In Java, "C:\\Users\\..." becomes the actual string "C:\Users\..." (single backslashes)
            // The tokenizer extracts the content between quotes as-is, so literal will be "C:\Users\..."
            String source = "load \"C:\\Users\\Me\\Documents\\Business\\sales.csv\"\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(4, tokens.size(), "Should have 4 tokens");
            
            // LOAD
            assertEquals(TokenType.LOAD, tokens.get(0).getType());
            assertEquals("load", tokens.get(0).getOriginalString());
            assertNull(tokens.get(0).getLiteral());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            // STRING_LITERAL
            // Note: The tokenizer preserves backslashes literally from the source string
            // When source is "C:\\Users\\..." (which becomes "C:\Users\..." in Java),
            // the tokenizer extracts "C:\Users\..." (single backslashes) as the literal
            assertEquals(TokenType.STRING_LITERAL, tokens.get(1).getType());
            assertEquals("\"C:\\Users\\Me\\Documents\\Business\\sales.csv\"", tokens.get(1).getOriginalString());
            // The tokenizer extracts the content between quotes as-is, so literal matches what's in the actual source string
            assertEquals("C:\\Users\\Me\\Documents\\Business\\sales.csv", tokens.get(1).getLiteral());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(6, tokens.get(1).getColumn());
            
            // NEWLINE
            assertEquals(TokenType.NEWLINE, tokens.get(2).getType());
            assertEquals("\n", tokens.get(2).getOriginalString());
            assertNull(tokens.get(2).getLiteral());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(48, tokens.get(2).getColumn()); // Tokenizer produces column 48, ParserTest expects 53
            
            // EOF
            assertEquals(TokenType.EOF, tokens.get(3).getType());
            assertEquals("", tokens.get(3).getOriginalString());
            assertNull(tokens.get(3).getLiteral());
            assertEquals(2, tokens.get(3).getLine());
            assertEquals(1, tokens.get(3).getColumn());
        }
        
        @Test
        public void testUseColumnsStatement() {
            String source = "use columns 'Region', 'Revenue'\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(7, tokens.size(), "Should have 7 tokens");
            
            // USE
            assertEquals(TokenType.USE, tokens.get(0).getType());
            assertEquals("use", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            // COLUMNS
            assertEquals(TokenType.COLUMNS, tokens.get(1).getType());
            assertEquals("columns", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(5, tokens.get(1).getColumn());
            
            // COLUMN_NAME 'Region'
            assertEquals(TokenType.COLUMN_NAME, tokens.get(2).getType());
            assertEquals("'Region'", tokens.get(2).getOriginalString());
            assertEquals("Region", tokens.get(2).getLiteral());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(13, tokens.get(2).getColumn());
            
            // COMMA
            assertEquals(TokenType.COMMA, tokens.get(3).getType());
            assertEquals(",", tokens.get(3).getOriginalString());
            assertEquals(1, tokens.get(3).getLine());
            assertEquals(21, tokens.get(3).getColumn());
            
            // COLUMN_NAME 'Revenue'
            assertEquals(TokenType.COLUMN_NAME, tokens.get(4).getType());
            assertEquals("'Revenue'", tokens.get(4).getOriginalString());
            assertEquals("Revenue", tokens.get(4).getLiteral());
            assertEquals(1, tokens.get(4).getLine());
            assertEquals(23, tokens.get(4).getColumn());
            
            // NEWLINE
            assertEquals(TokenType.NEWLINE, tokens.get(5).getType());
            assertEquals(1, tokens.get(5).getLine());
            
            // EOF
            assertEquals(TokenType.EOF, tokens.get(6).getType());
            assertEquals(2, tokens.get(6).getLine());
        }
        
        @Test
        public void testDropColumnsStatement() {
            String source = "drop columns 'Costs'\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(5, tokens.size(), "Should have 5 tokens");
            
            assertEquals(TokenType.DROP, tokens.get(0).getType());
            assertEquals("drop", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.COLUMNS, tokens.get(1).getType());
            assertEquals("columns", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(6, tokens.get(1).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(2).getType());
            assertEquals("'Costs'", tokens.get(2).getOriginalString());
            assertEquals("Costs", tokens.get(2).getLiteral());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(14, tokens.get(2).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(3).getType());
            assertEquals(TokenType.EOF, tokens.get(4).getType());
        }
        
        @Test
        public void testKeepRowsWhereStatement() {
            String source = "keep rows where 'Category' = \"Electronics\"\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(8, tokens.size(), "Should have 8 tokens");
            
            assertEquals(TokenType.KEEP, tokens.get(0).getType());
            assertEquals("keep", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.ROWS, tokens.get(1).getType());
            assertEquals("rows", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(6, tokens.get(1).getColumn());
            
            assertEquals(TokenType.WHERE, tokens.get(2).getType());
            assertEquals("where", tokens.get(2).getOriginalString());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(11, tokens.get(2).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(3).getType());
            assertEquals("'Category'", tokens.get(3).getOriginalString());
            assertEquals("Category", tokens.get(3).getLiteral());
            assertEquals(1, tokens.get(3).getLine());
            assertEquals(17, tokens.get(3).getColumn());
            
            assertEquals(TokenType.EQUALS, tokens.get(4).getType());
            assertEquals("=", tokens.get(4).getOriginalString());
            assertEquals(1, tokens.get(4).getLine());
            assertEquals(28, tokens.get(4).getColumn());
            
            assertEquals(TokenType.STRING_LITERAL, tokens.get(5).getType());
            assertEquals("\"Electronics\"", tokens.get(5).getOriginalString());
            assertEquals("Electronics", tokens.get(5).getLiteral());
            assertEquals(1, tokens.get(5).getLine());
            assertEquals(30, tokens.get(5).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(6).getType());
            assertEquals(TokenType.EOF, tokens.get(7).getType());
        }
        
        @Test
        public void testDropRowsWhereMissingStatement() {
            String source = "drop rows where 'Region' = missing\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(8, tokens.size(), "Should have 8 tokens");
            
            assertEquals(TokenType.DROP, tokens.get(0).getType());
            assertEquals("drop", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.ROWS, tokens.get(1).getType());
            assertEquals("rows", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(6, tokens.get(1).getColumn());
            
            assertEquals(TokenType.WHERE, tokens.get(2).getType());
            assertEquals("where", tokens.get(2).getOriginalString());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(11, tokens.get(2).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(3).getType());
            assertEquals("'Region'", tokens.get(3).getOriginalString());
            assertEquals("Region", tokens.get(3).getLiteral());
            assertEquals(1, tokens.get(3).getLine());
            assertEquals(17, tokens.get(3).getColumn());
            
            assertEquals(TokenType.EQUALS, tokens.get(4).getType());
            assertEquals("=", tokens.get(4).getOriginalString());
            assertEquals(1, tokens.get(4).getLine());
            assertEquals(26, tokens.get(4).getColumn());
            
            assertEquals(TokenType.MISSING, tokens.get(5).getType());
            assertEquals("missing", tokens.get(5).getOriginalString());
            assertEquals(1, tokens.get(5).getLine());
            assertEquals(28, tokens.get(5).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(6).getType());
            assertEquals(TokenType.EOF, tokens.get(7).getType());
        }
        
        @Test
        public void testNewColumnStatement() {
            String source = "new column 'Profit' as 'Revenue' - 'Costs'\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(9, tokens.size(), "Should have 9 tokens");
            
            assertEquals(TokenType.NEW, tokens.get(0).getType());
            assertEquals("new", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.COLUMN, tokens.get(1).getType());
            assertEquals("column", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(5, tokens.get(1).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(2).getType());
            assertEquals("'Profit'", tokens.get(2).getOriginalString());
            assertEquals("Profit", tokens.get(2).getLiteral());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(12, tokens.get(2).getColumn());
            
            assertEquals(TokenType.AS, tokens.get(3).getType());
            assertEquals("as", tokens.get(3).getOriginalString());
            assertEquals(1, tokens.get(3).getLine());
            assertEquals(21, tokens.get(3).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(4).getType());
            assertEquals("'Revenue'", tokens.get(4).getOriginalString());
            assertEquals("Revenue", tokens.get(4).getLiteral());
            assertEquals(1, tokens.get(4).getLine());
            assertEquals(24, tokens.get(4).getColumn());
            
            assertEquals(TokenType.MINUS, tokens.get(5).getType());
            assertEquals("-", tokens.get(5).getOriginalString());
            assertEquals(1, tokens.get(5).getLine());
            assertEquals(34, tokens.get(5).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(6).getType());
            assertEquals("'Costs'", tokens.get(6).getOriginalString());
            assertEquals("Costs", tokens.get(6).getLiteral());
            assertEquals(1, tokens.get(6).getLine());
            assertEquals(36, tokens.get(6).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(7).getType());
            assertEquals(TokenType.EOF, tokens.get(8).getType());
        }
        
        @Test
        public void testRenameSingleColumnStatement() {
            String source = "rename 'Revenue' to 'Sales'\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(6, tokens.size(), "Should have 6 tokens");
            
            assertEquals(TokenType.RENAME, tokens.get(0).getType());
            assertEquals("rename", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(1).getType());
            assertEquals("'Revenue'", tokens.get(1).getOriginalString());
            assertEquals("Revenue", tokens.get(1).getLiteral());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(8, tokens.get(1).getColumn());
            
            assertEquals(TokenType.TO, tokens.get(2).getType());
            assertEquals("to", tokens.get(2).getOriginalString());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(18, tokens.get(2).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(3).getType());
            assertEquals("'Sales'", tokens.get(3).getOriginalString());
            assertEquals("Sales", tokens.get(3).getLiteral());
            assertEquals(1, tokens.get(3).getLine());
            assertEquals(21, tokens.get(3).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(4).getType());
            assertEquals(TokenType.EOF, tokens.get(5).getType());
        }
        
        @Test
        public void testRenameAllStatement() {
            String source = "rename all\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(4, tokens.size(), "Should have 4 tokens");
            
            assertEquals(TokenType.RENAME, tokens.get(0).getType());
            assertEquals("rename", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.ALL, tokens.get(1).getType());
            assertEquals("all", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(8, tokens.get(1).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(2).getType());
            assertEquals(TokenType.EOF, tokens.get(3).getType());
        }
        
        @Test
        public void testSortByStatement() {
            String source = "sort by 'Revenue'\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(5, tokens.size(), "Should have 5 tokens");
            
            assertEquals(TokenType.SORT, tokens.get(0).getType());
            assertEquals("sort", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.BY, tokens.get(1).getType());
            assertEquals("by", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(6, tokens.get(1).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(2).getType());
            assertEquals("'Revenue'", tokens.get(2).getOriginalString());
            assertEquals("Revenue", tokens.get(2).getLiteral());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(9, tokens.get(2).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(3).getType());
            assertEquals(TokenType.EOF, tokens.get(4).getType());
        }
        
        @Test
        public void testSortByMultipleColumnsStatement() {
            String source = "sort by 'Region':ascending, 'Revenue':descending\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(11, tokens.size(), "Should have 11 tokens"); // SORT, BY, COLUMN_NAME, COLON, ASCENDING, COMMA, COLUMN_NAME, COLON, DESCENDING, NEWLINE, EOF
            
            assertEquals(TokenType.SORT, tokens.get(0).getType());
            assertEquals("sort", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.BY, tokens.get(1).getType());
            assertEquals("by", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(6, tokens.get(1).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(2).getType());
            assertEquals("'Region'", tokens.get(2).getOriginalString());
            assertEquals("Region", tokens.get(2).getLiteral());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(9, tokens.get(2).getColumn());
            
            assertEquals(TokenType.COLON, tokens.get(3).getType());
            assertEquals(":", tokens.get(3).getOriginalString());
            assertEquals(1, tokens.get(3).getLine());
            assertEquals(17, tokens.get(3).getColumn()); // Tokenizer produces column 17, ParserTest expects 18
            
            assertEquals(TokenType.ASCENDING, tokens.get(4).getType());
            assertEquals("ascending", tokens.get(4).getOriginalString());
            assertEquals(1, tokens.get(4).getLine());
            assertEquals(18, tokens.get(4).getColumn()); // Tokenizer produces column 18, ParserTest expects 19
            
            assertEquals(TokenType.COMMA, tokens.get(5).getType());
            assertEquals(",", tokens.get(5).getOriginalString());
            assertEquals(1, tokens.get(5).getLine());
            assertEquals(27, tokens.get(5).getColumn()); // Tokenizer produces column 27, ParserTest expects 29
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(6).getType());
            assertEquals("'Revenue'", tokens.get(6).getOriginalString());
            assertEquals("Revenue", tokens.get(6).getLiteral());
            assertEquals(1, tokens.get(6).getLine());
            assertEquals(29, tokens.get(6).getColumn()); // Tokenizer produces column 29, ParserTest expects 31
            
            assertEquals(TokenType.COLON, tokens.get(7).getType());
            assertEquals(":", tokens.get(7).getOriginalString());
            assertEquals(1, tokens.get(7).getLine());
            assertEquals(38, tokens.get(7).getColumn()); // Tokenizer produces column 38, ParserTest expects 41
            
            assertEquals(TokenType.DESCENDING, tokens.get(8).getType());
            assertEquals("descending", tokens.get(8).getOriginalString());
            assertEquals(1, tokens.get(8).getLine());
            assertEquals(39, tokens.get(8).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(9).getType());
            assertEquals(TokenType.EOF, tokens.get(10).getType());
        }
        
        @Test
        public void testOutputSummaryStatement() {
            String source = "output summary of 'Revenue', 'Costs'\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(8, tokens.size(), "Should have 8 tokens");
            
            assertEquals(TokenType.OUTPUT, tokens.get(0).getType());
            assertEquals("output", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.SUMMARY, tokens.get(1).getType());
            assertEquals("summary", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(8, tokens.get(1).getColumn());
            
            assertEquals(TokenType.OF, tokens.get(2).getType());
            assertEquals("of", tokens.get(2).getOriginalString());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(16, tokens.get(2).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(3).getType());
            assertEquals("'Revenue'", tokens.get(3).getOriginalString());
            assertEquals("Revenue", tokens.get(3).getLiteral());
            assertEquals(1, tokens.get(3).getLine());
            assertEquals(19, tokens.get(3).getColumn());
            
            assertEquals(TokenType.COMMA, tokens.get(4).getType());
            assertEquals(",", tokens.get(4).getOriginalString());
            assertEquals(1, tokens.get(4).getLine());
            assertEquals(28, tokens.get(4).getColumn()); // Tokenizer produces column 28, ParserTest expects 29
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(5).getType());
            assertEquals("'Costs'", tokens.get(5).getOriginalString());
            assertEquals("Costs", tokens.get(5).getLiteral());
            assertEquals(1, tokens.get(5).getLine());
            assertEquals(30, tokens.get(5).getColumn()); // Tokenizer produces column 30, ParserTest expects 31
            
            assertEquals(TokenType.NEWLINE, tokens.get(6).getType());
            assertEquals(TokenType.EOF, tokens.get(7).getType());
        }
        
        @Test
        public void testOutputMeanStatement() {
            String source = "output mean of 'Revenue'\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(6, tokens.size(), "Should have 6 tokens");
            
            assertEquals(TokenType.OUTPUT, tokens.get(0).getType());
            assertEquals("output", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.MEAN, tokens.get(1).getType());
            assertEquals("mean", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(8, tokens.get(1).getColumn());
            
            assertEquals(TokenType.OF, tokens.get(2).getType());
            assertEquals("of", tokens.get(2).getOriginalString());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(13, tokens.get(2).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(3).getType());
            assertEquals("'Revenue'", tokens.get(3).getOriginalString());
            assertEquals("Revenue", tokens.get(3).getLiteral());
            assertEquals(1, tokens.get(3).getLine());
            assertEquals(16, tokens.get(3).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(4).getType());
            assertEquals(TokenType.EOF, tokens.get(5).getType());
        }
        
        @Test
        public void testOutputCountRowsStatement() {
            String source = "output count rows\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(5, tokens.size(), "Should have 5 tokens");
            
            assertEquals(TokenType.OUTPUT, tokens.get(0).getType());
            assertEquals("output", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.COUNT, tokens.get(1).getType());
            assertEquals("count", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(8, tokens.get(1).getColumn());
            
            assertEquals(TokenType.ROWS, tokens.get(2).getType());
            assertEquals("rows", tokens.get(2).getOriginalString());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(14, tokens.get(2).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(3).getType());
            assertEquals(TokenType.EOF, tokens.get(4).getType());
        }
        
        @Test
        public void testOutputScatterPlotStatement() {
            String source = "output scatter plot of 'Revenue' vs 'Costs'\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(8, tokens.size(), "Should have 8 tokens");
            
            assertEquals(TokenType.OUTPUT, tokens.get(0).getType());
            assertEquals("output", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.SCATTERPLOT, tokens.get(1).getType());
            assertEquals("scatter plot", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(8, tokens.get(1).getColumn());
            
            assertEquals(TokenType.OF, tokens.get(2).getType());
            assertEquals("of", tokens.get(2).getOriginalString());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(21, tokens.get(2).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(3).getType());
            assertEquals("'Revenue'", tokens.get(3).getOriginalString());
            assertEquals("Revenue", tokens.get(3).getLiteral());
            assertEquals(1, tokens.get(3).getLine());
            assertEquals(24, tokens.get(3).getColumn());
            
            assertEquals(TokenType.VS, tokens.get(4).getType());
            assertEquals("vs", tokens.get(4).getOriginalString());
            assertEquals(1, tokens.get(4).getLine());
            assertEquals(34, tokens.get(4).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(5).getType());
            assertEquals("'Costs'", tokens.get(5).getOriginalString());
            assertEquals("Costs", tokens.get(5).getLiteral());
            assertEquals(1, tokens.get(5).getLine());
            assertEquals(37, tokens.get(5).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(6).getType());
            assertEquals(TokenType.EOF, tokens.get(7).getType());
        }
        
        @Test
        public void testOutputBarChartStatement() {
            String source = "output bar chart of 'Revenue' by 'Region'\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(8, tokens.size(), "Should have 8 tokens");
            
            assertEquals(TokenType.OUTPUT, tokens.get(0).getType());
            assertEquals("output", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.BARCHART, tokens.get(1).getType());
            assertEquals("bar chart", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(8, tokens.get(1).getColumn());
            
            assertEquals(TokenType.OF, tokens.get(2).getType());
            assertEquals("of", tokens.get(2).getOriginalString());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(18, tokens.get(2).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(3).getType());
            assertEquals("'Revenue'", tokens.get(3).getOriginalString());
            assertEquals("Revenue", tokens.get(3).getLiteral());
            assertEquals(1, tokens.get(3).getLine());
            assertEquals(21, tokens.get(3).getColumn());
            
            assertEquals(TokenType.BY, tokens.get(4).getType());
            assertEquals("by", tokens.get(4).getOriginalString());
            assertEquals(1, tokens.get(4).getLine());
            assertEquals(31, tokens.get(4).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(5).getType());
            assertEquals("'Region'", tokens.get(5).getOriginalString());
            assertEquals("Region", tokens.get(5).getLiteral());
            assertEquals(1, tokens.get(5).getLine());
            assertEquals(34, tokens.get(5).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(6).getType());
            assertEquals(TokenType.EOF, tokens.get(7).getType());
        }
        
        @Test
        public void testOutputHistogramStatement() {
            String source = "output histogram of 'Revenue'\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(6, tokens.size(), "Should have 6 tokens");
            
            assertEquals(TokenType.OUTPUT, tokens.get(0).getType());
            assertEquals("output", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.HISTOGRAM, tokens.get(1).getType());
            assertEquals("histogram", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(8, tokens.get(1).getColumn());
            
            assertEquals(TokenType.OF, tokens.get(2).getType());
            assertEquals("of", tokens.get(2).getOriginalString());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(18, tokens.get(2).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(3).getType());
            assertEquals("'Revenue'", tokens.get(3).getOriginalString());
            assertEquals("Revenue", tokens.get(3).getLiteral());
            assertEquals(1, tokens.get(3).getLine());
            assertEquals(21, tokens.get(3).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(4).getType());
            assertEquals(TokenType.EOF, tokens.get(5).getType());
        }
    }
    
    @Nested
    class CompoundConditionTests {
        
        @Test
        public void testKeepRowsWithAndCondition() {
            String source = "keep rows where 'Region' = \"BC\" and 'Price' < 20\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(12, tokens.size(), "Should have 12 tokens");
            
            assertEquals(TokenType.KEEP, tokens.get(0).getType());
            assertEquals("keep", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.ROWS, tokens.get(1).getType());
            assertEquals("rows", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(6, tokens.get(1).getColumn());
            
            assertEquals(TokenType.WHERE, tokens.get(2).getType());
            assertEquals("where", tokens.get(2).getOriginalString());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(11, tokens.get(2).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(3).getType());
            assertEquals("'Region'", tokens.get(3).getOriginalString());
            assertEquals("Region", tokens.get(3).getLiteral());
            assertEquals(1, tokens.get(3).getLine());
            assertEquals(17, tokens.get(3).getColumn());
            
            assertEquals(TokenType.EQUALS, tokens.get(4).getType());
            assertEquals("=", tokens.get(4).getOriginalString());
            assertEquals(1, tokens.get(4).getLine());
            assertEquals(26, tokens.get(4).getColumn());
            
            assertEquals(TokenType.STRING_LITERAL, tokens.get(5).getType());
            assertEquals("\"BC\"", tokens.get(5).getOriginalString());
            assertEquals("BC", tokens.get(5).getLiteral());
            assertEquals(1, tokens.get(5).getLine());
            assertEquals(28, tokens.get(5).getColumn());
            
            assertEquals(TokenType.AND, tokens.get(6).getType());
            assertEquals("and", tokens.get(6).getOriginalString());
            assertEquals(1, tokens.get(6).getLine());
            assertEquals(33, tokens.get(6).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(7).getType());
            assertEquals("'Price'", tokens.get(7).getOriginalString());
            assertEquals("Price", tokens.get(7).getLiteral());
            assertEquals(1, tokens.get(7).getLine());
            assertEquals(37, tokens.get(7).getColumn());
            
            assertEquals(TokenType.LESS_THAN, tokens.get(8).getType());
            assertEquals("<", tokens.get(8).getOriginalString());
            assertEquals(1, tokens.get(8).getLine());
            assertEquals(45, tokens.get(8).getColumn());
            
            assertEquals(TokenType.NUMBER_LITERAL, tokens.get(9).getType());
            assertEquals("20", tokens.get(9).getOriginalString());
            assertEquals(20, tokens.get(9).getLiteral());
            assertEquals(1, tokens.get(9).getLine());
            assertEquals(47, tokens.get(9).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(10).getType());
            assertEquals(TokenType.EOF, tokens.get(11).getType());
        }
        
        @Test
        public void testDropRowsWithComplexCondition() {
            String source = "drop rows where ('Region' = \"BC\" and 'Price' < 20) or 'Region' = \"Alberta\"\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(18, tokens.size(), "Should have 18 tokens");
            
            assertEquals(TokenType.DROP, tokens.get(0).getType());
            assertEquals("drop", tokens.get(0).getOriginalString());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.ROWS, tokens.get(1).getType());
            assertEquals("rows", tokens.get(1).getOriginalString());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(6, tokens.get(1).getColumn());
            
            assertEquals(TokenType.WHERE, tokens.get(2).getType());
            assertEquals("where", tokens.get(2).getOriginalString());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(11, tokens.get(2).getColumn());
            
            assertEquals(TokenType.LPAREN, tokens.get(3).getType());
            assertEquals("(", tokens.get(3).getOriginalString());
            assertEquals(1, tokens.get(3).getLine());
            assertEquals(17, tokens.get(3).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(4).getType());
            assertEquals("'Region'", tokens.get(4).getOriginalString());
            assertEquals("Region", tokens.get(4).getLiteral());
            assertEquals(1, tokens.get(4).getLine());
            assertEquals(18, tokens.get(4).getColumn());
            
            assertEquals(TokenType.EQUALS, tokens.get(5).getType());
            assertEquals("=", tokens.get(5).getOriginalString());
            assertEquals(1, tokens.get(5).getLine());
            assertEquals(27, tokens.get(5).getColumn());
            
            assertEquals(TokenType.STRING_LITERAL, tokens.get(6).getType());
            assertEquals("\"BC\"", tokens.get(6).getOriginalString());
            assertEquals("BC", tokens.get(6).getLiteral());
            assertEquals(1, tokens.get(6).getLine());
            assertEquals(29, tokens.get(6).getColumn());
            
            assertEquals(TokenType.AND, tokens.get(7).getType());
            assertEquals("and", tokens.get(7).getOriginalString());
            assertEquals(1, tokens.get(7).getLine());
            assertEquals(34, tokens.get(7).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(8).getType());
            assertEquals("'Price'", tokens.get(8).getOriginalString());
            assertEquals("Price", tokens.get(8).getLiteral());
            assertEquals(1, tokens.get(8).getLine());
            assertEquals(38, tokens.get(8).getColumn());
            
            assertEquals(TokenType.LESS_THAN, tokens.get(9).getType());
            assertEquals("<", tokens.get(9).getOriginalString());
            assertEquals(1, tokens.get(9).getLine());
            assertEquals(46, tokens.get(9).getColumn());
            
            assertEquals(TokenType.NUMBER_LITERAL, tokens.get(10).getType());
            assertEquals("20", tokens.get(10).getOriginalString());
            assertEquals(20, tokens.get(10).getLiteral());
            assertEquals(1, tokens.get(10).getLine());
            assertEquals(48, tokens.get(10).getColumn());
            
            assertEquals(TokenType.RPAREN, tokens.get(11).getType());
            assertEquals(")", tokens.get(11).getOriginalString());
            assertEquals(1, tokens.get(11).getLine());
            assertEquals(50, tokens.get(11).getColumn());
            
            assertEquals(TokenType.OR, tokens.get(12).getType());
            assertEquals("or", tokens.get(12).getOriginalString());
            assertEquals(1, tokens.get(12).getLine());
            assertEquals(52, tokens.get(12).getColumn());
            
            assertEquals(TokenType.COLUMN_NAME, tokens.get(13).getType());
            assertEquals("'Region'", tokens.get(13).getOriginalString());
            assertEquals("Region", tokens.get(13).getLiteral());
            assertEquals(1, tokens.get(13).getLine());
            assertEquals(55, tokens.get(13).getColumn());
            
            assertEquals(TokenType.EQUALS, tokens.get(14).getType());
            assertEquals("=", tokens.get(14).getOriginalString());
            assertEquals(1, tokens.get(14).getLine());
            assertEquals(64, tokens.get(14).getColumn());
            
            assertEquals(TokenType.STRING_LITERAL, tokens.get(15).getType());
            assertEquals("\"Alberta\"", tokens.get(15).getOriginalString());
            assertEquals("Alberta", tokens.get(15).getLiteral());
            assertEquals(1, tokens.get(15).getLine());
            assertEquals(66, tokens.get(15).getColumn());
            
            assertEquals(TokenType.NEWLINE, tokens.get(16).getType());
            assertEquals(TokenType.EOF, tokens.get(17).getType());
        }
    }
    
    @Nested
    class IndentationTests {
        
        @Test
        public void testIfOtherwiseBlockIndentation() {
            String source = "if count rows >= 10000:\n" +
                          "    output summary of 'Revenue'\n" +
                          "else if count rows >= 5000:\n" +
                          "    output summary of 'Revenue', 'Costs'\n" +
                          "otherwise:\n" +
                          "    output summary of 'Revenue'\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            // Verify token count
            assertTrue(tokens.size() >= 30, "Should have at least 30 tokens");
            
            // Line 1: if count rows >= 10000:
            int idx = 0;
            assertEquals(TokenType.IF, tokens.get(idx++).getType());
            assertEquals(TokenType.COUNT, tokens.get(idx++).getType());
            assertEquals(TokenType.ROWS, tokens.get(idx++).getType());
            assertEquals(TokenType.GREATER_EQUAL, tokens.get(idx++).getType());
            assertEquals(TokenType.NUMBER_LITERAL, tokens.get(idx++).getType());
            assertEquals(TokenType.COLON, tokens.get(idx++).getType());
            assertEquals(TokenType.NEWLINE, tokens.get(idx++).getType());
            
            // Line 2:     output summary of 'Revenue'
            assertEquals(TokenType.INDENT, tokens.get(idx).getType());
            assertEquals("    ", tokens.get(idx).getOriginalString());
            assertEquals(2, tokens.get(idx).getLine());
            assertEquals(1, tokens.get(idx++).getColumn());
            
            assertEquals(TokenType.OUTPUT, tokens.get(idx++).getType());
            assertEquals(TokenType.SUMMARY, tokens.get(idx++).getType());
            assertEquals(TokenType.OF, tokens.get(idx++).getType());
            assertEquals(TokenType.COLUMN_NAME, tokens.get(idx++).getType());
            assertEquals(TokenType.NEWLINE, tokens.get(idx++).getType());
            
            // Line 3: else if count rows >= 5000:
            assertEquals(TokenType.DEDENT, tokens.get(idx).getType());
            assertEquals(3, tokens.get(idx).getLine());
            assertEquals(1, tokens.get(idx++).getColumn());
            
            assertEquals(TokenType.ELSE, tokens.get(idx++).getType());
            assertEquals(TokenType.IF, tokens.get(idx++).getType());
            assertEquals(TokenType.COUNT, tokens.get(idx++).getType());
            assertEquals(TokenType.ROWS, tokens.get(idx++).getType());
            assertEquals(TokenType.GREATER_EQUAL, tokens.get(idx++).getType());
            assertEquals(TokenType.NUMBER_LITERAL, tokens.get(idx++).getType());
            assertEquals(TokenType.COLON, tokens.get(idx++).getType());
            assertEquals(TokenType.NEWLINE, tokens.get(idx++).getType());
            
            // Line 4:     output summary of 'Revenue', 'Costs'
            assertEquals(TokenType.INDENT, tokens.get(idx).getType());
            assertEquals(4, tokens.get(idx).getLine());
            assertEquals(1, tokens.get(idx++).getColumn());
            
            assertEquals(TokenType.OUTPUT, tokens.get(idx++).getType());
            assertEquals(TokenType.SUMMARY, tokens.get(idx++).getType());
            assertEquals(TokenType.OF, tokens.get(idx++).getType());
            assertEquals(TokenType.COLUMN_NAME, tokens.get(idx++).getType());
            assertEquals(TokenType.COMMA, tokens.get(idx++).getType());
            assertEquals(TokenType.COLUMN_NAME, tokens.get(idx++).getType());
            assertEquals(TokenType.NEWLINE, tokens.get(idx++).getType());
            
            // Line 5: otherwise:
            assertEquals(TokenType.DEDENT, tokens.get(idx).getType());
            assertEquals(5, tokens.get(idx).getLine());
            assertEquals(1, tokens.get(idx++).getColumn());
            
            assertEquals(TokenType.OTHERWISE, tokens.get(idx++).getType());
            assertEquals(TokenType.COLON, tokens.get(idx++).getType());
            assertEquals(TokenType.NEWLINE, tokens.get(idx++).getType());
            
            // Line 6:     output summary of 'Revenue'
            assertEquals(TokenType.INDENT, tokens.get(idx).getType());
            assertEquals(6, tokens.get(idx).getLine());
            assertEquals(1, tokens.get(idx++).getColumn());
            
            assertEquals(TokenType.OUTPUT, tokens.get(idx++).getType());
            assertEquals(TokenType.SUMMARY, tokens.get(idx++).getType());
            assertEquals(TokenType.OF, tokens.get(idx++).getType());
            assertEquals(TokenType.COLUMN_NAME, tokens.get(idx++).getType());
            assertEquals(TokenType.NEWLINE, tokens.get(idx++).getType());
            
            // End of file - DEDENT and EOF
            assertEquals(TokenType.DEDENT, tokens.get(idx).getType());
            assertEquals(7, tokens.get(idx).getLine());
            assertEquals(1, tokens.get(idx++).getColumn());
            
            assertEquals(TokenType.EOF, tokens.get(idx).getType());
        }
        
        @Test
        public void testNestedIfOtherwiseIndentation() {
            String source = "if mode of 'Region' = \"BC\":\n" +
                          "    output summary of 'Revenue'\n" +
                          "    drop rows where 'Region' = \"BC\"\n" +
                          "    if mode of 'Region' = \"Alberta\":\n" +
                          "        output summary of 'Revenue'\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            // Verify INDENT/DEDENT tokens at correct positions
            boolean foundFirstIndent = false;
            boolean foundSecondIndent = false;
            boolean foundDedent = false;
            
            for (int i = 0; i < tokens.size(); i++) {
                Token token = tokens.get(i);
                if (token.getType() == TokenType.INDENT) {
                    if (token.getLine() == 2 && token.getColumn() == 1) {
                        foundFirstIndent = true;
                        assertEquals("    ", token.getOriginalString());
                    } else if (token.getLine() == 5 && token.getColumn() == 1) {
                        foundSecondIndent = true;
                        assertEquals("        ", token.getOriginalString());
                    }
                } else if (token.getType() == TokenType.DEDENT) {
                    if (token.getLine() == 6) {
                        foundDedent = true;
                    }
                }
            }
            
            assertTrue(foundFirstIndent, "Should find INDENT token at line 2");
            assertTrue(foundSecondIndent, "Should find nested INDENT token at line 5");
            assertTrue(foundDedent, "Should find DEDENT token");
        }
        
        @Test
        public void testFunctionCall() {
            String source = "CreateSalesReport()\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            assertEquals(5, tokens.size(), "Should have 5 tokens");
            
            assertEquals(TokenType.IDENTIFIER, tokens.get(0).getType());
            assertEquals("CreateSalesReport", tokens.get(0).getOriginalString());
            assertNull(tokens.get(0).getLiteral());
            assertEquals(1, tokens.get(0).getLine());
            assertEquals(1, tokens.get(0).getColumn());
            
            assertEquals(TokenType.LPAREN, tokens.get(1).getType());
            assertEquals("(", tokens.get(1).getOriginalString());
            assertNull(tokens.get(1).getLiteral());
            assertEquals(1, tokens.get(1).getLine());
            assertEquals(18, tokens.get(1).getColumn()); // Tokenizer produces column 18, ParserTest expects 19
            
            assertEquals(TokenType.RPAREN, tokens.get(2).getType());
            assertEquals(")", tokens.get(2).getOriginalString());
            assertNull(tokens.get(2).getLiteral());
            assertEquals(1, tokens.get(2).getLine());
            assertEquals(19, tokens.get(2).getColumn()); // Tokenizer produces column 19, ParserTest expects 20
            
            assertEquals(TokenType.NEWLINE, tokens.get(3).getType());
            assertEquals(TokenType.EOF, tokens.get(4).getType());
        }
        
        @Test
        public void testFilterByStatusExample() {
            // Example from prompt: consistent 4-space indentation
            String source = "define FilterByStatus(status:text, includeNA:boolean):\n" +
                          "    if includeNA:\n" +
                          "        keep rows where 'Status' = status or 'Status' = missing\n" +
                          "    otherwise:\n" +
                          "        keep rows where 'Status' = status\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            // Find INDENT/DEDENT tokens
            int indentCount = 0;
            int dedentCount = 0;
            Token indentLine2 = null, indentLine3 = null, dedentLine4 = null, indentLine5 = null;
            Token dedentEof1 = null, dedentEof2 = null;
            
            for (Token token : tokens) {
                if (token.getType() == TokenType.INDENT) {
                    indentCount++;
                    if (token.getLine() == 2) {
                        indentLine2 = token;
                        assertEquals("    ", token.getOriginalString());
                    } else if (token.getLine() == 3) {
                        indentLine3 = token;
                        assertEquals("        ", token.getOriginalString());
                    } else if (token.getLine() == 5) {
                        indentLine5 = token;
                        assertEquals("        ", token.getOriginalString());
                    }
                } else if (token.getType() == TokenType.DEDENT) {
                    dedentCount++;
                    if (token.getLine() == 4) {
                        dedentLine4 = token;
                        assertEquals("", token.getOriginalString());
                    } else if (token.getType() == TokenType.DEDENT && dedentEof1 == null && token.getLine() > 5) {
                        dedentEof1 = token;
                    } else if (token.getType() == TokenType.DEDENT && dedentEof1 != null && dedentEof2 == null) {
                        dedentEof2 = token;
                    }
                }
            }
            
            assertNotNull(indentLine2, "Should have INDENT at line 2");
            assertNotNull(indentLine3, "Should have INDENT at line 3");
            assertNotNull(dedentLine4, "Should have DEDENT at line 4");
            assertNotNull(indentLine5, "Should have INDENT at line 5");
            assertTrue(dedentCount >= 3, "Should have at least 3 DEDENT tokens (one at line 4, two at EOF)");
        }
        
        @Test
        public void testInconsistentSpacingExample() {
            // Example from prompt: inconsistent but valid relative indentation
            String source = "define FilterByStatus(status:text, includeNA:boolean):\n" +
                          "  if includeNA:\n" +
                          "     keep rows where 'Status' = status or 'Status' = missing\n" +
                          "  otherwise:\n" +
                          "   keep rows where 'Status' = status\n";
            List<Token> tokens = new Tokenizer(source).tokenize();
            
            // Verify INDENT/DEDENT sequence
            // Line 2 (2 spaces): INDENT("  ")
            // Line 3 (5 spaces): INDENT("     ")
            // Line 4 (2 spaces): DEDENT("")
            // Line 5 (3 spaces): INDENT("   ")
            // EOF: DEDENT(""), DEDENT("")
            
            Token indentLine2 = null, indentLine3 = null, dedentLine4 = null, indentLine5 = null;
            int dedentEofCount = 0;
            
            for (Token token : tokens) {
                if (token.getType() == TokenType.INDENT) {
                    if (token.getLine() == 2) {
                        indentLine2 = token;
                        assertEquals("  ", token.getOriginalString());
                    } else if (token.getLine() == 3) {
                        indentLine3 = token;
                        assertEquals("     ", token.getOriginalString());
                    } else if (token.getLine() == 5) {
                        indentLine5 = token;
                        assertEquals("   ", token.getOriginalString());
                    }
                } else if (token.getType() == TokenType.DEDENT) {
                    if (token.getLine() == 4) {
                        dedentLine4 = token;
                        assertEquals("", token.getOriginalString());
                    } else if (token.getLine() > 5) {
                        dedentEofCount++;
                    }
                }
            }
            
            assertNotNull(indentLine2, "Should have INDENT(\"  \") at line 2");
            assertNotNull(indentLine3, "Should have INDENT(\"     \") at line 3");
            assertNotNull(dedentLine4, "Should have DEDENT at line 4");
            assertNotNull(indentLine5, "Should have INDENT(\"   \") at line 5");
            assertEquals(2, dedentEofCount, "Should have 2 DEDENT tokens at EOF");
        }
    }
}
