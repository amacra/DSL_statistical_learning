package dsl.parser;

public abstract class Literal extends Expression {
    public Literal(int line, int col) {
        super(line, col);
    }
}
