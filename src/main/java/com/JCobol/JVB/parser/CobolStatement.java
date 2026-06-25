package com.JCobol.JVB.parser;

import java.util.ArrayList;
import java.util.List;

public class CobolStatement {

    public enum Type {
        VAR,
        IF,
        ELSE,
        END_IF,
        WHILE,
        END_WHILE,
        RETURN,
        DISPLAY,
        END_METHOD
    }

    private Type type;
    private String rawLine;
    private String condition;
    private String variableName;
    private String assignmentValue;
    private String returnValue;
    private String displayValue;
    private final List<CobolStatement> children = new ArrayList<>();

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getRawLine() {
        return rawLine;
    }

    public void setRawLine(String rawLine) {
        this.rawLine = rawLine;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getVariableName() {
        return variableName;
    }

    public void setVariableName(String variableName) {
        this.variableName = variableName;
    }

    public String getAssignmentValue() {
        return assignmentValue;
    }

    public void setAssignmentValue(String assignmentValue) {
        this.assignmentValue = assignmentValue;
    }

    public String getReturnValue() {
        return returnValue;
    }

    public void setReturnValue(String returnValue) {
        this.returnValue = returnValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    public void setDisplayValue(String displayValue) {
        this.displayValue = displayValue;
    }

    public List<CobolStatement> getChildren() {
        return children;
    }

    public void addChild(CobolStatement child) {
        children.add(child);
    }
}
