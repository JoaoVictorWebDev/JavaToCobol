package com.JCobol.JVB.ast;

import com.JCobol.JVB.converter.*;
import com.JCobol.JVB.parser.CobolMethod;
import com.JCobol.JVB.parser.CobolStatement;
import org.springframework.stereotype.Component;

@Component
public class CobolToJavaVisitor {

    private int indentLevel = 2;

    private String getIndent() {
        return "    ".repeat(indentLevel);
    }

    public String visit(CobolMethod method) {
        StringBuilder sb = new StringBuilder();

        sb.append(getIndent()).append(CobolMethodConverter.convertMethodHeader(method)).append("\n");
        indentLevel++;

        for (CobolStatement stmt : method.getStatements()) {
            visitStatement(stmt, sb);
        }

        indentLevel--;
        sb.append(getIndent()).append(CobolMethodConverter.convertMethodFooter()).append("\n");

        return sb.toString();
    }

    private void visitStatement(CobolStatement stmt, StringBuilder sb) {
        switch (stmt.getType()) {
            case VAR -> visitVar(stmt, sb);
            case IF -> visitIf(stmt, sb);
            case WHILE -> visitWhile(stmt, sb);
            case RETURN -> visitReturn(stmt, sb);
            case DISPLAY -> visitDisplay(stmt, sb);
            case END_IF, END_WHILE, ELSE -> {}
        }
    }

    private void visitVar(CobolStatement stmt, StringBuilder sb) {
        String line = CobolLoopConverter.convertVarIncrement(stmt);
        sb.append(getIndent()).append(line).append("\n");
    }

    private void visitIf(CobolStatement stmt, StringBuilder sb) {
        String condition = CobolConditionConverter.convertCondition(stmt.getCondition());
        sb.append(getIndent()).append("if (").append(condition).append(") {\n");
        indentLevel++;

        for (CobolStatement child : stmt.getChildren()) {
            if (child.getType() == CobolStatement.Type.ELSE) {
                indentLevel--;
                sb.append(getIndent()).append("} else {\n");
                indentLevel++;
                for (CobolStatement elseChild : child.getChildren()) {
                    visitStatement(elseChild, sb);
                }
            } else {
                visitStatement(child, sb);
            }
        }

        indentLevel--;
        sb.append(getIndent()).append("}\n");
    }

    private void visitWhile(CobolStatement stmt, StringBuilder sb) {
        String condition = CobolConditionConverter.convertCondition(stmt.getCondition());
        sb.append(getIndent()).append("while (").append(condition).append(") {\n");
        indentLevel++;

        for (CobolStatement child : stmt.getChildren()) {
            visitStatement(child, sb);
        }

        indentLevel--;
        sb.append(getIndent()).append("}\n");
    }

    private void visitReturn(CobolStatement stmt, StringBuilder sb) {
        if (stmt.getReturnValue() != null) {
            String value = CobolConditionConverter.convertCondition(stmt.getReturnValue());
            sb.append(getIndent()).append("return ").append(value).append(";\n");
        } else {
            sb.append(getIndent()).append("return;\n");
        }
    }

    private void visitDisplay(CobolStatement stmt, StringBuilder sb) {
        String value = CobolOutputConverter.convertDisplayValue(stmt.getDisplayValue());
        sb.append(getIndent()).append("System.out.println(").append(value).append(");\n");
    }
}
