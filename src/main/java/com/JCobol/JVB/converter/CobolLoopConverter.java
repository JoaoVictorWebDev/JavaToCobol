package com.JCobol.JVB.converter;

import com.JCobol.JVB.parser.CobolStatement;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CobolLoopConverter {

    private static final Pattern VAR_INIT_PATTERN = Pattern.compile("(\\S+)\\s*,\\s*INIT=(.+)");

    public static String convertWhileToJava(CobolStatement whileStmt, int indentLevel) {
        String indent = "    ".repeat(indentLevel);
        String condition = CobolConditionConverter.convertCondition(whileStmt.getCondition());

        StringBuilder sb = new StringBuilder();
        sb.append(indent).append("while (").append(condition).append(") {\n");

        for (CobolStatement child : whileStmt.getChildren()) {
            if (child.getType() == CobolStatement.Type.VAR) {
                String varLine = convertVarIncrement(child);
                sb.append("    ".repeat(indentLevel + 1)).append(varLine).append("\n");
            } else if (child.getType() == CobolStatement.Type.IF) {
                sb.append(CobolConditionConverter.convertCondition(child.getCondition()));
            } else if (child.getType() == CobolStatement.Type.DISPLAY) {
                sb.append(indent).append("    ").append("System.out.println(")
                        .append(CobolOutputConverter.convertDisplayValue(child.getDisplayValue())).append(");\n");
            }
        }

        sb.append(indent).append("}\n");
        return sb.toString();
    }

    public static String convertVarIncrement(CobolStatement varStmt) {
        String name = varStmt.getVariableName().toLowerCase();
        String initValue = varStmt.getAssignmentValue();

        if (initValue == null) {
            return name + "++;";
        }

        Matcher matcher = VAR_INIT_PATTERN.matcher(initValue.strip());
        if (matcher.matches()) {
            String target = matcher.group(1).toLowerCase();
            String expression = matcher.group(2).strip().toLowerCase();

            if (expression.equals(target + "+1")) {
                return target + "++;";
            } else if (expression.equals(target + "-1")) {
                return target + "--;";
            } else {
                return target + " = " + expression + ";";
            }
        }

        String value = initValue.strip().toLowerCase();
        if (value.endsWith("++")) {
            return value.substring(0, value.length() - 2) + "++;";
        } else if (value.endsWith("--")) {
            return value.substring(0, value.length() - 2) + "--;";
        }

        return name + " = " + value + ";";
    }
}
