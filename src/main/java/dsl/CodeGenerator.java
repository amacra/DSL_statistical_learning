package dsl;

import dsl.parser.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CodeGenerator {

    private boolean outputsInitialized = false;
    /** When true, data-modifying statements use R's <<- to assign to global scope (for use inside functions). */
    private boolean isInsideFunction = false;
    /** Names of column-type parameters in the current function scope, used to emit !!sym() in R. */
    private Set<String> columnParams = new HashSet<>();

    // generated code used to assign <<- vs <- by Composer 1
    public String generate(Program program) {
        StringBuilder sb = new StringBuilder();
        sb.append("library(tidyverse)\n");
        sb.append("outputs <- list()\n");  // Ensure outputs exists before any code (including function bodies) runs
        outputsInitialized = true;

        if (program == null || program.getStatements() == null || program.getStatements().isEmpty()) {
            throw new IllegalStateException("Program must contain at least one statement");
        }

        Statement first = program.getStatements().get(0);
        if (!(first instanceof LoadStatement)) {
            throw new IllegalStateException("First statement must be a load statement");
        }

        for (Statement stmt : program.getStatements()) {
            appendStatement(sb, stmt, "");
        }

        return sb.toString();
    }

    public String generateProduction(Program program, String outputDataPath, String resultsPath) {
        String base = generate(program);
        StringBuilder sb = new StringBuilder(base);
        return generateRWithAppendString(sb, outputDataPath, resultsPath);
    }

    private void appendStatement(StringBuilder sb, Statement stmt, String indent) {
        if (stmt == null) {
            return;
        }

        if (stmt instanceof LoadStatement) {
            sb.append(indent).append(generateLoad((LoadStatement) stmt)).append("\n");
        } else if (stmt instanceof UseColumnsStatement) {
            sb.append(indent).append(generateUseColumns((UseColumnsStatement) stmt)).append("\n");
        } else if (stmt instanceof DropColumnsStatement) {
            sb.append(indent).append(generateDropColumns((DropColumnsStatement) stmt)).append("\n");
        } else if (stmt instanceof KeepRowsStatement) {
            sb.append(indent).append(generateKeepRows((KeepRowsStatement) stmt)).append("\n");
        } else if (stmt instanceof DropRowsStatement) {
            sb.append(indent).append(generateDropRows((DropRowsStatement) stmt)).append("\n");
        } else if (stmt instanceof NewColumnStatement) {
            sb.append(indent).append(generateNewColumn((NewColumnStatement) stmt)).append("\n");
        } else if (stmt instanceof RenameStatement) {
            sb.append(indent).append(generateRename((RenameStatement) stmt)).append("\n");
        } else if (stmt instanceof SortStatement) {
            sb.append(indent).append(generateSort((SortStatement) stmt)).append("\n");
        } else if (stmt instanceof OutputStatement) {
            sb.append(indent).append(generateOutput((OutputStatement) stmt)).append("\n");
        } else if (stmt instanceof IfStatement) {
            IfStatement ifStmt = (IfStatement) stmt;
            if (!outputsInitialized && ifContainsOutput(ifStmt)) {
                outputsInitialized = true;
                sb.append(indent).append("outputs <- list()\n");
            }
            sb.append(indent).append(generateIf(ifStmt, indent)).append("\n");
        } else if (stmt instanceof FunctionDefinition) {
            sb.append(indent).append(generateFunctionDefinition((FunctionDefinition) stmt, indent)).append("\n");
        } else if (stmt instanceof FunctionCall) {
            sb.append(indent).append(generateFunctionCall((FunctionCall) stmt)).append("\n");
        } else {
            throw new IllegalArgumentException("Unsupported statement type: " + stmt.getClass().getName());
        }
    }

    private String generateLoad(LoadStatement stmt) {
        if (stmt == null || stmt.getPath() == null || stmt.getPath().getString() == null
                || stmt.getPath().getString().isBlank()) {
            throw new UnsupportedOperationException("Load statement requires a file path");
        }

        String path = "output/uploads/" + stmt.getPath().getString();
        if (Files.notExists(Paths.get(path))) {
            System.out.println(Paths.get(path));
            throw new UnsupportedOperationException("Load statement file not found: " + path);
        }

        return "data <- read.csv(\"" + path + "\", stringsAsFactors = FALSE)";
    }

    private String generateUseColumns(UseColumnsStatement stmt) {
        if (stmt == null || stmt.getNames() == null || stmt.getNames().isEmpty()) {
            throw new UnsupportedOperationException("Use columns statement requires at least one column");
        }

        StringBuilder columns = new StringBuilder();
        for (ColumnName name : stmt.getNames()) {
            // Note: If the column name does not exist in dataset at runtime, R will throw an error
            if (name == null || name.getName() == null || name.getName().isBlank()) {
                throw new UnsupportedOperationException("Use columns statement requires a valid column name");
            }
            if (columns.length() > 0) {
                columns.append(", ");
            }
            columns.append(name.getName());
        }

        return "data <- data %>% select(" + columns + ")";
    }

    private String generateDropColumns(DropColumnsStatement stmt) {
        if (stmt == null || stmt.getNames() == null || stmt.getNames().isEmpty()) {
            throw new UnsupportedOperationException("Drop columns statement requires at least one column");
        }

        StringBuilder columns = new StringBuilder();
        for (ColumnName name : stmt.getNames()) {
            // Note: If the column name does not exist in dataset at runtime, R will throw an error
            if (name == null || name.getName() == null || name.getName().isBlank()) {
                throw new UnsupportedOperationException("Drop columns statement requires a valid column name");
            }
            if (columns.length() > 0) {
                columns.append(", ");
            }
            columns.append("-").append(name.getName());
        }

        return "data <- data %>% select(" + columns + ")";
    }

    /** Start Code Generated by GitHub Copilot on [2026-02-09] */

    private String generateKeepRows(KeepRowsStatement stmt) {
        if (stmt == null || stmt.getCondition() == null) {
            throw new UnsupportedOperationException("Keep rows statement requires a condition");
        }

        String condition = generateConditionExpression(stmt.getCondition());
        condition = stripOuterParentheses(condition);
        return "data " + dataAssignOp() + " data %>% filter(" + condition + ")";
    }

    private String stripOuterParentheses(String condition) {
        if (condition == null) {
            return null;
        }

        if (condition.length() >= 2 && condition.startsWith("(") && condition.endsWith(")")) {
            return condition.substring(1, condition.length() - 1);
        }

        return condition;
    }

    /** Returns <- for normal scope, <<- when inside a function (to modify global data). */
    private String dataAssignOp() {
        return isInsideFunction ? "<<-" : "<-";
    }

    private String generateDropRows(DropRowsStatement stmt) {
        if (stmt == null || stmt.getCondition() == null) {
            throw new UnsupportedOperationException("Drop rows statement requires a condition");
        }

        if (stmt.getCondition() instanceof ComparisonExpr) {
            String inverted = generateInvertedComparison((ComparisonExpr) stmt.getCondition());
            return "data <- data %>% filter(" + inverted + ")";
        }

        String condition = generateConditionExpression(stmt.getCondition());
        condition = stripOuterParentheses(condition);
        if (condition.startsWith("!!")) {
            condition = condition.substring(2);
        }

        if (condition.startsWith("!")) {
            String unnegated = stripOuterParentheses(condition.substring(1));
            return "data <- data %>% filter(" + unnegated + ")";
        }

        if (condition.startsWith("is.na(")) {
            return "data <- data %>% filter(!" + condition + ")";
        }

        return "data <- data %>% filter(!(" + condition + "))";
    }

    private String generateInvertedComparison(ComparisonExpr expr) {
        Expression leftExpr = expr.getLeft();
        Expression rightExpr = expr.getRight();

        boolean leftMissing = leftExpr instanceof MissingLiteral;
        boolean rightMissing = rightExpr instanceof MissingLiteral;

        if (leftMissing || rightMissing) {
            String condition = generateComparisonExpression(expr);
            if (condition.startsWith("!")) {
                return condition.substring(1);
            }
            return "!" + condition;
        }

        String left = generateValueExpression(leftExpr);
        String right = generateValueExpression(rightExpr);
        String op = invertComparisonOperator(expr.getOp());
        return left + " " + op + " " + right;
    }

    private String invertComparisonOperator(CompOperator op) {
        switch (op) {
            case EQUALS:
                return "!=";
            case NOT_EQUALS:
                return "==";
            case GREATER_THAN:
                return "<=";
            case GREATER_EQUAL:
                return "<";
            case LESS_THAN:
                return ">=";
            case LESS_EQUAL:
                return ">";
            default:
                throw new UnsupportedOperationException("Unsupported comparison operator: " + op);
        }
    }

    private String generateConditionExpression(Expression expr) {

        if (expr instanceof ComparisonExpr) {
            return generateComparisonExpression((ComparisonExpr) expr);
        }

        if (expr instanceof LogicalExpr) {
            LogicalExpr logical = (LogicalExpr) expr;
            String left = generateConditionExpression(logical.getLeft());
            String right = generateConditionExpression(logical.getRight());
            String op = logical.getOp() == LogicalOperator.AND ? "&" : "|";
            return "(" + left + " " + op + " " + right + ")";
        }

        if (expr instanceof BooleanLiteral) {
            return ((BooleanLiteral) expr).getValue() ? "TRUE" : "FALSE";
        }

        return generateValueExpression(expr);
    }

    private String generateComparisonExpression(ComparisonExpr expr) {
        Expression leftExpr = expr.getLeft();
        Expression rightExpr = expr.getRight();

        boolean leftMissing = leftExpr instanceof MissingLiteral;
        boolean rightMissing = rightExpr instanceof MissingLiteral;

        if (leftMissing || rightMissing) {
            Expression nonMissing = leftMissing ? rightExpr : leftExpr;
            String target = generateValueExpression(nonMissing);
            if (expr.getOp() == CompOperator.EQUALS) {
                return "is.na(" + target + ")";
            }
            if (expr.getOp() == CompOperator.NOT_EQUALS) {
                return "!is.na(" + target + ")";
            }
            throw new UnsupportedOperationException("Missing literal can only be compared with equals or not equals");
        }

        String left = generateValueExpression(leftExpr);
        String right = generateValueExpression(rightExpr);
        String op = mapComparisonOperator(expr.getOp());
        return left + " " + op + " " + right;
    }

    private String mapComparisonOperator(CompOperator op) {
        switch (op) {
            case EQUALS:
                return "==";
            case NOT_EQUALS:
                return "!=";
            case GREATER_THAN:
                return ">";
            case GREATER_EQUAL:
                return ">=";
            case LESS_THAN:
                return "<";
            case LESS_EQUAL:
                return "<=";
            default:
                throw new UnsupportedOperationException("Unsupported comparison operator: " + op);
        }
    }

    private String generateValueExpression(Expression expr) {
        if (expr instanceof ColumnName) {
            ColumnName column = (ColumnName) expr;
            if (column.getName() == null || column.getName().isBlank()) {
                throw new UnsupportedOperationException("Column name is required");
            }
            return column.getName();
        }

        if (expr instanceof ColumnLiteral) {
            ColumnLiteral column = (ColumnLiteral) expr;
            if (column.getName() == null || column.getName().isBlank()) {
                throw new UnsupportedOperationException("Column name is required");
            }
            return column.getName();
        }

        if (expr instanceof ParameterReference) {
            ParameterReference ref = (ParameterReference) expr;
            if (ref.getName() == null || ref.getName().isBlank()) {
                throw new UnsupportedOperationException("Parameter reference requires a name");
            }
            if (columnParams.contains(ref.getName())) {
                return "!!sym(" + ref.getName() + ")";
            }
            return ref.getName();
        }

        if (expr instanceof StringLiteral) {
            StringLiteral literal = (StringLiteral) expr;
            if (literal.getString() == null) {
                throw new UnsupportedOperationException("String literal requires a value");
            }
            return "\"" + literal.getString() + "\"";
        }

        if (expr instanceof NumberLiteral) {
            return formatNumber(((NumberLiteral) expr).getNum());
        }

        if (expr instanceof BooleanLiteral) {
            return ((BooleanLiteral) expr).getValue() ? "TRUE" : "FALSE";
        }

        if (expr instanceof MeanExpr) {
            MeanExpr mean = (MeanExpr) expr;
            ColumnName column = mean.getColumn();
            if (column == null || column.getName() == null || column.getName().isBlank()) {
                throw new UnsupportedOperationException("Mean expression requires a column");
            }
            return "mean(pull(data, " + column.getName() + "))";
        }

        if (expr instanceof Statistics) {
            return generateStatisticsExpression((Statistics) expr);
        }

        throw new UnsupportedOperationException("Unsupported expression type: " + expr.getClass().getName());
    }

    private String formatNumber(float value) {
        if (value == Math.rint(value)) {
            return Long.toString((long) value);
        }
        return java.math.BigDecimal.valueOf((double) value)
                .stripTrailingZeros()
                .toPlainString();
    }

    /** End Code Generated by GitHub Copilot on [2026-02-09] */

    private String generateNewColumn(NewColumnStatement stmt) {
        if (stmt == null || stmt.getName() == null || stmt.getExpr() == null) {
            throw new UnsupportedOperationException("New column statement requires a name and expression");
        }

        String expr = generateNewColumnExpression(stmt.getExpr());
        boolean isDynamic = stmt.getName() instanceof ParameterReference
                && columnParams.contains(((ParameterReference) stmt.getName()).getName());
        if (isDynamic) {
            String name = "!!sym(" + ((ParameterReference) stmt.getName()).getName() + ")";
            return "data <- data %>% mutate(" + name + " := " + expr + ")";
        }
        String name = generateNewColumnName(stmt.getName());
        return "data <- data %>% mutate(" + name + " = " + expr + ")";
    }

    private String generateNewColumnName(Expression nameExpr) {
        if (nameExpr instanceof ColumnName) {
            ColumnName column = (ColumnName) nameExpr;
            if (column.getName() == null || column.getName().isBlank()) {
                throw new UnsupportedOperationException("New column statement requires a name and expression");
            }
            return column.getName();
        }

        if (nameExpr instanceof ColumnLiteral) {
            ColumnLiteral column = (ColumnLiteral) nameExpr;
            if (column.getName() == null || column.getName().isBlank()) {
                throw new UnsupportedOperationException("New column statement requires a name and expression");
            }
            return column.getName();
        }

        if (nameExpr instanceof ParameterReference) {
            ParameterReference ref = (ParameterReference) nameExpr;
            if (ref.getName() == null || ref.getName().isBlank()) {
                throw new UnsupportedOperationException("New column statement requires a name and expression");
            }
            return ref.getName();
        }

        throw new UnsupportedOperationException("New column statement requires a name and expression");
    }

    private String generateNewColumnExpression(Expression expr) {
        if (expr instanceof ArithmeticExpr) {
            return generateArithmeticExpression((ArithmeticExpr) expr);
        }

        if (expr instanceof ComparisonExpr) {
            return generateComparisonExpression((ComparisonExpr) expr);
        }

        if (expr instanceof LogicalExpr) {
            return generateConditionExpression(expr);
        }

        if (expr instanceof BooleanLiteral) {
            return ((BooleanLiteral) expr).getValue() ? "TRUE" : "FALSE";
        }

        return generateValueExpression(expr);
    }

    private String generateArithmeticExpression(ArithmeticExpr expr) {
        String left = generateArithmeticOperand(expr.getLeft());
        String right = generateArithmeticOperand(expr.getRight());
        String op = mapArithmeticOperator(expr.getOp());
        return left + " " + op + " " + right;
    }

    private String generateArithmeticOperand(Expression expr) {
        if (expr instanceof ArithmeticExpr) {
            return generateArithmeticExpression((ArithmeticExpr) expr);
        }
        return generateValueExpression(expr);
    }

    private String mapArithmeticOperator(NumOperator op) {
        switch (op) {
            case PLUS:
                return "+";
            case MINUS:
                return "-";
            case MULTIPLY:
                return "*";
            case DIVIDE:
                return "/";
            default:
                throw new UnsupportedOperationException("Unsupported arithmetic operator: " + op);
        }
    }

    private String generateRename(RenameStatement stmt) {
        if (stmt == null) {
            throw new UnsupportedOperationException("Rename statement requires column names");
        }

        if (stmt.isAll()) {
            List<ColumnName> newNames = stmt.getNewNames();
            if (newNames == null || newNames.isEmpty()) {
                return "data <- data %>% rename_with(~ tolower(gsub(\" \", \"_\", .x)))";
            }

            return "data <- data %>% setNames(c(" + formatColumnNameList(newNames, true) + "))";
        }

        List<ColumnName> oldNames = stmt.getOldNames();
        List<ColumnName> newNames = stmt.getNewNames();
        if (oldNames == null || oldNames.isEmpty() || newNames == null || newNames.isEmpty()) {
            throw new UnsupportedOperationException("Rename statement requires old and new column names");
        }

        if (oldNames.size() != newNames.size()) {
            throw new UnsupportedOperationException("Rename statement requires the same number of old and new column names");
        }

        StringBuilder mappings = new StringBuilder();
        for (int i = 0; i < oldNames.size(); i++) {
            String oldName = formatColumnName(oldNames.get(i));
            String newName = formatColumnName(newNames.get(i));
            if (mappings.length() > 0) {
                mappings.append(", ");
            }
            mappings.append(newName).append(" = ").append(oldName);
        }

        return "data <- data %>% rename(" + mappings + ")";
    }

    private String formatColumnNameList(List<ColumnName> names, boolean quote) {
        StringBuilder sb = new StringBuilder();
        for (ColumnName name : names) {
            String value = formatColumnName(name);
            if (sb.length() > 0) {
                sb.append(", ");
            }
            if (quote) {
                sb.append("\"").append(value).append("\"");
            } else {
                sb.append(value);
            }
        }
        return sb.toString();
    }

    private String formatColumnName(ColumnName name) {
        if (name == null || name.getName() == null || name.getName().isBlank()) {
            throw new UnsupportedOperationException("Rename statement requires valid column names");
        }
        return name.getName();
    }

    private String generateSort(SortStatement stmt) {
        if (stmt == null || stmt.getSortSpecs() == null || stmt.getSortSpecs().isEmpty()) {
            throw new UnsupportedOperationException("Sort statement requires at least one sort spec");
        }

        StringBuilder specs = new StringBuilder();
        for (SortSpec spec : stmt.getSortSpecs()) {
            if (spec == null || spec.getColumn() == null || spec.getColumn().getName() == null
                    || spec.getColumn().getName().isBlank()) {
                throw new UnsupportedOperationException("Sort statement requires a valid column name");
            }

            String column = spec.getColumn().getName();
            if (specs.length() > 0) {
                specs.append(", ");
            }

            if (spec.isAscending()) {
                specs.append(column);
            } else {
                specs.append("desc(").append(column).append(")");
            }
        }

        return "data <- data %>% arrange(" + specs + ")";
    }

    /** Start Code Generated by GitHub Copilot on [2026-02-09] */
    private String generateOutput(OutputStatement stmt) {
        if (stmt == null || stmt.getOut() == null) {
            throw new UnsupportedOperationException("Output statement requires an expression");
        }

        String outputExpr = generateOutputExpression(stmt.getOut());
        String assignOp = isInsideFunction ? "<<-" : "<-";
        boolean isSummary = stmt.getOut() instanceof SummaryExpr;

        StringBuilder lines = new StringBuilder();
        if (!outputsInitialized) {
            outputsInitialized = true;
            lines.append("outputs <- list()\n");
        }
        // START: help render markdown summary properly - Composer 21 Feb 2026
        if (isSummary) {
            lines.append("{ .tmp_out ").append(assignOp).append(" ").append(outputExpr)
                 .append("; attr(.tmp_out, \"output_type\") ").append(assignOp)
                 .append(" \"summary\"; outputs[[length(outputs) + 1]] ").append(assignOp)
                 .append(" .tmp_out }");
        } else {
            lines.append("outputs[[length(outputs) + 1]] ").append(assignOp).append(" ").append(outputExpr);
        }
        // END: help render markdown summary properly - Composer 21 Feb 2026
        return lines.toString();
    }

    private String generateOutputExpression(Expression expr) {
        if (expr instanceof Plots) {
            return generatePlotExpression((Plots) expr);
        }

        if (expr instanceof Statistics) {
            return generateStatisticsExpression((Statistics) expr);
        }

        if (expr instanceof ComparisonExpr || expr instanceof LogicalExpr || expr instanceof BooleanLiteral) {
            return generateConditionExpression(expr);
        }

        return generateValueExpression(expr);
    }

    private String generateStatisticsExpression(Statistics expr) {
        if (expr instanceof MeanExpr) {
            MeanExpr mean = (MeanExpr) expr;
            ColumnName column = mean.getColumn();
            String col = requireColumnName(column, "Mean expression requires a column");
            return "mean(pull(data, " + col + "))";
        }

        if (expr instanceof MedianExpr) {
            ColumnName column = ((MedianExpr) expr).getColumn();
            String col = requireColumnName(column, "Median expression requires a column");
            return "median(pull(data, " + col + "))";
        }

        if (expr instanceof ModeExpr) {
            ColumnName column = ((ModeExpr) expr).getColumn();
            String col = requireColumnName(column, "Mode expression requires a column");
            return "mode(pull(data, " + col + "))";
        }

        if (expr instanceof SdExpr) {
            ColumnName column = ((SdExpr) expr).getColumn();
            String col = requireColumnName(column, "Standard deviation expression requires a column");
            return "sd(pull(data, " + col + "))";
        }

        if (expr instanceof CountRowsExpr) {
            CountRowsExpr count = (CountRowsExpr) expr;
            if (count.getCond() == null) {
                return "nrow(data)";
            }
            String condition = generateConditionExpression(count.getCond());
            condition = stripOuterParentheses(condition);
            return "nrow(data %>% filter(" + condition + "))";
        }

        if (expr instanceof CountColumnsExpr) {
            return "ncol(data)";
        }

        if (expr instanceof SummaryExpr) {
            SummaryExpr summary = (SummaryExpr) expr;
            List<ColumnName> columns = summary.getColumns();
            // fix "Region Mode: character" issue
            String factorConvert = " %>% mutate(across(where(is.character), as.factor))";
            if (columns == null || columns.isEmpty()) {
                return "summary(data" + factorConvert + ")";
            }
            return "summary(data %>% select(" + formatColumnNames(columns) + ")" + factorConvert + ")";
        }

        throw new UnsupportedOperationException("Unsupported statistics expression: " + expr.getClass().getName());
    }

    private String generatePlotExpression(Plots plot) {
        if (plot instanceof ScatterPlotExpr) {
            ScatterPlotExpr scatter = (ScatterPlotExpr) plot;
            String x = requireColumnName(scatter.getX(), "Scatter plot requires an x column");
            String y = requireColumnName(scatter.getY(), "Scatter plot requires a y column");
            ColumnName groupBy = scatter.getGroupBy();
            if (groupBy == null) {
                return "ggplot(data, aes(x = " + x + ", y = " + y + ")) + geom_point()";
            }
            String group = requireColumnName(groupBy, "Scatter plot requires a group-by column");
            return "ggplot(data, aes(x = " + x + ", y = " + y + ", color = " + group + ")) + geom_point()";
        }

        if (plot instanceof BarPlotExpr) {
            String x = requireColumnName(plot.getX(), "Bar plot requires an x column");
            ColumnName groupBy = plot.getGroupBy();
            if (groupBy == null) {
                return "ggplot(data, aes(x = " + x + ")) + geom_bar()";
            }
            String group = requireColumnName(groupBy, "Bar plot requires a group-by column");
            return "ggplot(data, aes(x = " + group + ", y = " + x + ", fill = " + group + ")) + geom_bar(stat = \"identity\")";
        }

        if (plot instanceof HistogramExpr) {
            String x = requireColumnName(plot.getX(), "Histogram requires an x column");
            return "ggplot(data, aes(x = " + x + ")) + geom_histogram()";
        }

        throw new UnsupportedOperationException("Unsupported plot expression: " + plot.getClass().getName());
    }

    private String formatColumnNames(List<ColumnName> columns) {
        StringBuilder sb = new StringBuilder();
        for (ColumnName column : columns) {
            String name = requireColumnName(column, "Output statement requires a valid column name");
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(name);
        }
        return sb.toString();
    }

    private String requireColumnName(ColumnName column, String message) {
        if (column == null || column.getName() == null || column.getName().isBlank()) {
            throw new UnsupportedOperationException(message);
        }
        return column.getName();
    }


    private String generateIf(IfStatement stmt, String indent) {
        if (stmt == null || stmt.getCondition() == null) {
            throw new UnsupportedOperationException("If statement requires a condition");
        }

        if (stmt.getThenBlock() == null || stmt.getThenBlock().getStatements() == null) {
            throw new UnsupportedOperationException("If statement requires a then block");
        }

        StringBuilder sb = new StringBuilder();
        String condition = stripOuterParentheses(generateConditionExpression(stmt.getCondition()));

        sb.append("if (").append(condition).append(") {\n");
        appendBlockStatements(sb, stmt.getThenBlock(), indent + "  ");
        sb.append(indent).append("}");

        if (stmt.getElseIfClauses() != null) {
            for (ElseIfClause clause : stmt.getElseIfClauses()) {
                if (clause == null) {
                    continue;
                }
                if (clause.getComparisonExpr() == null) {
                    throw new UnsupportedOperationException("Else-if clause requires a condition");
                }
                if (clause.getThen() == null || clause.getThen().getStatements() == null) {
                    throw new UnsupportedOperationException("Else-if clause requires a then block");
                }

                String elseIfCondition = stripOuterParentheses(generateConditionExpression(clause.getComparisonExpr()));
                sb.append(" else if (").append(elseIfCondition).append(") {\n");
                appendBlockStatements(sb, clause.getThen(), indent + "  ");
                sb.append(indent).append("}");
            }
        }

        if (stmt.getOtherwiseBlock() != null) {
            if (stmt.getOtherwiseBlock().getStatements() == null) {
                throw new UnsupportedOperationException("Otherwise block requires statements");
            }
            sb.append(" else {\n");
            appendBlockStatements(sb, stmt.getOtherwiseBlock(), indent + "  ");
            sb.append(indent).append("}");
        }

        return sb.toString();
    }

    private boolean ifContainsOutput(IfStatement stmt) {
        if (stmt == null) {
            return false;
        }

        if (blockContainsOutput(stmt.getThenBlock())) {
            return true;
        }

        if (stmt.getElseIfClauses() != null) {
            for (ElseIfClause clause : stmt.getElseIfClauses()) {
                if (clause != null && blockContainsOutput(clause.getThen())) {
                    return true;
                }
            }
        }

        return blockContainsOutput(stmt.getOtherwiseBlock());
    }

    private boolean blockContainsOutput(Block block) {
        if (block == null || block.getStatements() == null) {
            return false;
        }

        for (Statement statement : block.getStatements()) {
            if (statement instanceof OutputStatement) {
                return true;
            }
            if (statement instanceof IfStatement && ifContainsOutput((IfStatement) statement)) {
                return true;
            }
        }

        return false;
    }

    private void appendBlockStatements(StringBuilder sb, Block block, String indent) {
        if (block == null || block.getStatements() == null) {
            return;
        }
        for (Statement statement : block.getStatements()) {
            appendStatement(sb, statement, indent);
        }
    }

    private String generateFunctionDefinition(FunctionDefinition stmt, String indent) {
        if (stmt == null || stmt.getBody() == null || stmt.getBody().getStatements() == null) {
            throw new UnsupportedOperationException("Function definition requires a body");
        }

        String name = stmt.getStringName();
        if (name == null || name.isBlank()) {
            throw new UnsupportedOperationException("Function definition requires a name");
        }

        List<Parameter> parameters = stmt.getParameters();
        String params = formatParameters(parameters);

        StringBuilder sb = new StringBuilder();
        sb.append(name).append(" <- function(").append(params).append(") {\n");
        boolean prev = isInsideFunction;
        Set<String> prevColumnParams = columnParams;
        isInsideFunction = true;
        columnParams = new HashSet<>();
        for (Parameter p : parameters) {
            if (p.getParamType() == ParamType.COLUMN) {
                columnParams.add(p.getStringName());
            }
        }
        try {
            appendBlockStatements(sb, stmt.getBody(), indent + "  ");
        } finally {
            isInsideFunction = prev;
            columnParams = prevColumnParams;
        }
        sb.append(indent).append("}");
        return sb.toString();
    }

    private String generateFunctionCall(FunctionCall stmt) {
        if (stmt == null) {
            throw new UnsupportedOperationException("Function call requires a name");
        }

        String name = stmt.getName();
        if (name == null || name.isBlank()) {
            throw new UnsupportedOperationException("Function call requires a name");
        }

        List<Argument> args = stmt.getArguments();
        if (args == null) {
            throw new UnsupportedOperationException("Function call requires an argument list");
        }

        String arguments = formatArguments(args);
        return name + "(" + arguments + ")";
    }

    private String formatParameters(List<Parameter> parameters) {
        if (parameters == null || parameters.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (Parameter parameter : parameters) {
            if (parameter == null || parameter.getStringName() == null || parameter.getStringName().isBlank()) {
                throw new UnsupportedOperationException("Function definition requires valid parameter names");
            }
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(parameter.getStringName());
        }
        return sb.toString();
    }

    private String formatArguments(List<Argument> args) {
        if (args.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (Argument arg : args) {
            if (arg == null || arg.getValue() == null) {
                throw new UnsupportedOperationException("Function call requires an argument value");
            }
            String value = formatArgumentValue(arg.getValue());
            if (sb.length() > 0) {
                sb.append(", ");
            }
            if (arg.getName() != null && !arg.getName().isBlank()) {
                sb.append(arg.getName()).append(" = ");
            }
            sb.append(value);
        }
        return sb.toString();
    }

    private String formatArgumentValue(Literal value) {
        if (value instanceof ColumnLiteral) {
            ColumnLiteral column = (ColumnLiteral) value;
            if (column.getName() == null || column.getName().isBlank()) {
                throw new UnsupportedOperationException("Function call requires a valid column name");
            }
            return "\"" + column.getName() + "\"";
        }

        if (value instanceof StringLiteral) {
            StringLiteral literal = (StringLiteral) value;
            if (literal.getString() == null) {
                throw new UnsupportedOperationException("Function call requires a string value");
            }
            return "\"" + literal.getString() + "\"";
        }

        if (value instanceof NumberLiteral) {
            return formatNumber(((NumberLiteral) value).getNum());
        }

        if (value instanceof BooleanLiteral) {
            return ((BooleanLiteral) value).getValue() ? "TRUE" : "FALSE";
        }

        if (value instanceof MissingLiteral) {
            return "NA";
        }

        throw new UnsupportedOperationException("Unsupported argument literal: " + value.getClass().getName());
    }
    
    /** End Code Generated by GitHub Copilot on [2026-02-09] */
    
    /** Start code generated by GitHub Copilot on [2026-02-06] */
    /**
    @SuppressWarnings("unused")
    private String generateRWithAppendString(StringBuilder sb, String outputDataPath, String resultsPath) {
        sb.append("if (!dir.exists(\"src/test/testData\")) dir.create(\"src/test/testData\", recursive = TRUE)\n");
        sb.append("write.csv(data, \"").append(outputDataPath).append("\", row.names = FALSE)\n");
        sb.append("if (file.exists(\"").append(resultsPath).append("\")) file.remove(\"").append(resultsPath).append("\")\n");
        sb.append("file.create(\"").append(resultsPath).append("\")\n");
        sb.append("for (i in seq_along(outputs)) {\n");
        sb.append("  item <- outputs[[i]]\n");
        sb.append("  if (inherits(item, \"ggplot\")) {\n");
        sb.append("    ggsave(\"").append("src/test/testData/rendered-output-[i].png").append("\", plot = item, width = 6, height = 4)\n");
        sb.append("    cat('## Plot\\n', file = \"").append(resultsPath).append("\", append = TRUE)\n");
        sb.append("    cat(paste0('![](', \"").append("src/test/testData/rendered-output-[i].png").append("\", \")\\n\\n\"), file = \"").append(resultsPath).append("\", append = TRUE)\n");
        sb.append("  } else {\n");
        sb.append("    cat('## Summary\\n', file = \"").append(resultsPath).append("\", append = TRUE)\n");
        sb.append("    cat(paste0(capture.output(item), collapse = \\\"\\n\\\"), file = \"").append(resultsPath).append("\", append = TRUE)\n");
        sb.append("    cat('\\n\\n', file = \"").append(resultsPath).append("\", append = TRUE)\n");
        sb.append("  }\n");
        sb.append("}\n");
        return sb.toString();
    }
    */
    /** End code generated by GitHub Copilot on [2026-02-06] */

    /** Start code generated by ChatGPT on Feb 13, 2026 */
    private String generateRWithAppendString(StringBuilder sb, String outputDataPath, String resultsPath) {
        // Where generated plots will be saved on disk (filesystem path)
        sb.append("plots_dir <- \"output/public/plots\"\n");
        sb.append("if (!dir.exists(plots_dir)) dir.create(plots_dir, recursive = TRUE)\n");

        // Save the final transformed dataset (CSV) to outputDataPath
        sb.append("write.csv(data, \"").append(outputDataPath).append("\", row.names = FALSE)\n");

        // Create / reset the markdown results file at resultsPath
        sb.append("if (file.exists(\"").append(resultsPath).append("\")) file.remove(\"").append(resultsPath).append("\")\n");
        sb.append("file.create(\"").append(resultsPath).append("\")\n");

        // Guard: outputs may not exist if no OutputStatement ran
        sb.append("if (!exists(\"outputs\")) outputs <- list()\n");

        sb.append("for (i in seq_along(outputs)) {\n");
        sb.append("  item <- outputs[[i]]\n");
        sb.append("  if (inherits(item, \"ggplot\")) {\n");

        // Unique plot path per output item
        sb.append("    img_file <- paste0(plots_dir, \"/rendered-output-\", i, \".png\")\n");
        sb.append("    ggsave(img_file, plot = item, width = 6, height = 4)\n");

        // Write markdown that references the image via URL path (/output/...)
        sb.append("    cat('#### Plot\\n', file = \"").append(resultsPath).append("\", append = TRUE)\n");
        sb.append("    cat(paste0('![](plots/rendered-output-', i, '.png)\\n\\n'), file = \"")
                .append(resultsPath).append("\", append = TRUE)\n");

        sb.append("  } else {\n");
        sb.append("    if (!is.null(attr(item, \"output_type\")) && attr(item, \"output_type\") == \"summary\") {\n");
        sb.append("      cat('#### Summary\\n', file = \"").append(resultsPath).append("\", append = TRUE)\n");
        sb.append("    }\n");
        sb.append("    cat('```\\n', file = \"").append(resultsPath).append("\", append = TRUE)\n");
        sb.append("    cat(paste0(capture.output(item), collapse = \"\\n\"), file = \"")
                .append(resultsPath).append("\", append = TRUE)\n");
        sb.append("    cat('\\n```\\n\\n', file = \"").append(resultsPath).append("\", append = TRUE)\n");
        sb.append("  }\n");
        sb.append("}\n");

        return sb.toString();
    }
}