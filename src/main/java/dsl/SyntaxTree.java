package dsl;

import java.util.List;
import dsl.parser.Node;
import dsl.parser.Statement;
import dsl.parser.Expression;
import dsl.parser.Block;
import dsl.Token;

public class SyntaxTree extends Node {
    private final List<Statement> statements;
    
    public SyntaxTree() {
        super(1, 1);
        this.statements = new java.util.ArrayList<>();
    }
    
    public SyntaxTree(List<Statement> statements, int line, int col) {
        super(line, col);
        this.statements = statements;
    }
    
    public List<Statement> getStatements() {
        return statements;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Program {\n");
        sb.append("    statements: [\n");
        if (statements.isEmpty()) {
            sb.append("    ]\n");
        } else {
            for (int i = 0; i < statements.size(); i++) {
                sb.append("        ");
                sb.append(formatStatement(statements.get(i), "        "));
                if (i < statements.size() - 1) {
                    sb.append(",");
                }
                sb.append("\n");
            }
            sb.append("    ]\n");
        }
        sb.append("}");
        return sb.toString();
    }
    
    protected String formatStatement(Statement stmt, String indent) {
        if (stmt == null) {
            return "null";
        }
        
        String className = stmt.getClass().getSimpleName();
        StringBuilder sb = new StringBuilder();
        sb.append(className).append(" {\n");
        
        // Use reflection or instanceof to format different statement types
        // For now, use a simple approach that works with common patterns
        String innerIndent = indent + "    ";
        
        // Try to format based on common patterns
        try {
            java.lang.reflect.Method[] methods = stmt.getClass().getMethods();
            boolean firstField = true;
            
            for (java.lang.reflect.Method method : methods) {
                String methodName = method.getName();
                if (methodName.startsWith("get") && method.getParameterCount() == 0) {
                    // Skip getLine, getCol from Node
                    if (methodName.equals("getLine") || methodName.equals("getCol") || 
                        methodName.equals("getClass")) {
                        continue;
                    }
                    
                    if (!firstField) {
                        sb.append(",\n");
                    }
                    firstField = false;
                    
                    String fieldName = methodName.substring(3);
                    // Convert getXxxToken to xxxToken, getXxx to xxx
                    if (fieldName.endsWith("Token")) {
                        fieldName = Character.toLowerCase(fieldName.charAt(0)) + fieldName.substring(1);
                    } else {
                        fieldName = Character.toLowerCase(fieldName.charAt(0)) + fieldName.substring(1);
                    }
                    
                    sb.append(innerIndent).append(fieldName).append(": ");
                    
                    Object value = method.invoke(stmt);
                    sb.append(formatValue(value, innerIndent));
                }
            }
            
            if (!firstField) {
                sb.append("\n");
            }
        } catch (Exception e) {
            // Fallback to simple class name if reflection fails
            sb.append(innerIndent).append("...\n");
        }
        
        sb.append(indent).append("}");
        return sb.toString();
    }
    
    protected String formatValue(Object value, String indent) {
        if (value == null) {
            return "null";
        }
        
        if (value instanceof Token) {
            return value.toString();
        } else if (value instanceof Expression) {
            return formatExpression((Expression) value, indent);
        } else if (value instanceof Block) {
            return formatBlock((Block) value, indent);
        } else if (value instanceof java.util.List) {
            return formatList((java.util.List<?>) value, indent);
        } else if (value instanceof String) {
            return "\"" + value + "\"";
        } else {
            return value.toString();
        }
    }
    
    protected String formatExpression(Expression expr, String indent) {
        if (expr == null) {
            return "null";
        }
        
        String className = expr.getClass().getSimpleName();
        StringBuilder sb = new StringBuilder();
        sb.append(className).append(" {\n");
        
        String innerIndent = indent + "    ";
        
        try {
            java.lang.reflect.Method[] methods = expr.getClass().getMethods();
            boolean firstField = true;
            
            for (java.lang.reflect.Method method : methods) {
                String methodName = method.getName();
                if (methodName.startsWith("get") && method.getParameterCount() == 0) {
                    if (methodName.equals("getLine") || methodName.equals("getCol") || 
                        methodName.equals("getClass")) {
                        continue;
                    }
                    
                    if (!firstField) {
                        sb.append(",\n");
                    }
                    firstField = false;
                    
                    String fieldName = methodName.substring(3);
                    fieldName = Character.toLowerCase(fieldName.charAt(0)) + fieldName.substring(1);
                    
                    sb.append(innerIndent).append(fieldName).append(": ");
                    
                    Object value = method.invoke(expr);
                    sb.append(formatValue(value, innerIndent));
                }
            }
            
            if (!firstField) {
                sb.append("\n");
            }
        } catch (Exception e) {
            sb.append(innerIndent).append("...\n");
        }
        
        sb.append(indent).append("}");
        return sb.toString();
    }
    
    protected String formatBlock(Block block, String indent) {
        if (block == null) {
            return "null";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Block {\n");
        sb.append(indent).append("    statements: [\n");
        
        if (block.getStatements().isEmpty()) {
            sb.append(indent).append("    ]\n");
        } else {
            for (int i = 0; i < block.getStatements().size(); i++) {
                sb.append(indent).append("        ");
                sb.append(formatStatement(block.getStatements().get(i), indent + "        "));
                if (i < block.getStatements().size() - 1) {
                    sb.append(",");
                }
                sb.append("\n");
            }
            sb.append(indent).append("    ]\n");
        }
        
        sb.append(indent).append("}");
        return sb.toString();
    }
    
    protected String formatList(java.util.List<?> list, String indent) {
        if (list == null) {
            return "null";
        }
        
        if (list.isEmpty()) {
            return "[]";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        
        for (int i = 0; i < list.size(); i++) {
            Object item = list.get(i);
            sb.append(indent).append("    ");
            sb.append(formatValue(item, indent + "    "));
            if (i < list.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        
        sb.append(indent).append("]");
        return sb.toString();
    }
}
