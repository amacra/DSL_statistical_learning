package dsl;

import java.util.List;

public class Parser {
    private final List<Token> tokens;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public SyntaxTree parse() throws ParseException {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
