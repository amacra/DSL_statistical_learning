package dsl.parser;

public abstract class Node {
    private final int line;
    private final int col;
    
    public Node(int line, int col) {
        this.line = line;
        this.col = col;
    }
    
    public int getLine() {
        return line;
    }
    
    public int getCol() {
        return col;
    }
}
