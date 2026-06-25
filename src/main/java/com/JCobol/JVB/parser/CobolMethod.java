package com.JCobol.JVB.parser;

import java.util.ArrayList;
import java.util.List;

public class CobolMethod {

    private String name;
    private final List<CobolStatement> statements = new ArrayList<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<CobolStatement> getStatements() {
        return statements;
    }

    public void addStatement(CobolStatement statement) {
        statements.add(statement);
    }
}
