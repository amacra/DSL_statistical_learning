package dsl;

import java.util.List;

public class DslParseService {

    /** Returns a human-readable parse result (tree or error message). */
    public static String parseToString(String input) {
        try {
            Tokenizer tokenizer = new Tokenizer(input);
            List<Token> tokens = tokenizer.tokenize();
            Parser parser = new Parser(tokens);
            SyntaxTree tree = parser.parse();
            return tree.toString();
        } catch (ParseException e) {
            return "Parse error: " + e.getMessage();
        } catch (Exception e) {
            return "Unexpected error: " + e.getClass().getSimpleName() + ": " + e.getMessage();
        }
    }
}