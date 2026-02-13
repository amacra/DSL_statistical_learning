package dsl;

import java.util.List;

public class DslParseService {

    /** For testing: returns a human-readable string of the syntax tree. */
    public static SyntaxTree parseToTree(String input) throws ParseException, Exception {
        Tokenizer tokenizer = new Tokenizer(input);
        List<Token> tokens = tokenizer.tokenize();
        Parser parser = new Parser(tokens);
        SyntaxTree tree = parser.parse();
        return tree;
    }

    /** For testing: returns a human-readable string of the syntax tree. */
    public static String parseToString(String input) {
        try {
            SyntaxTree tree = parseToTree(input);
            return tree.toString();
        } catch (ParseException e) {
            return "Parse error: " + e.getMessage();
        } catch (Exception e) {
            return "Unexpected error: " + e.getClass().getSimpleName() + ": " + e.getMessage();
        }
    }
}