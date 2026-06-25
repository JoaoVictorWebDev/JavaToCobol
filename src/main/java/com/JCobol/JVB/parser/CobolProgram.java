package com.JCobol.JVB.parser;

import java.util.ArrayList;
import java.util.List;

public class CobolProgram {

    private String programId;
    private final List<CobolVariable> variables = new ArrayList<>();
    private final List<CobolMethod> methods = new ArrayList<>();

    public String getProgramId() {
        return programId;
    }

    public void setProgramId(String programId) {
        this.programId = programId;
    }

    public List<CobolVariable> getVariables() {
        return variables;
    }

    public void addVariable(CobolVariable variable) {
        variables.add(variable);
    }

    public List<CobolMethod> getMethods() {
        return methods;
    }

    public void addMethod(CobolMethod method) {
        methods.add(method);
    }
}
