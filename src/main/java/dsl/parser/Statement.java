package dsl.parser;

public abstract class Statement extends Node {
    public Statement(int line, int col) {
        super(line, col);
    }
}
