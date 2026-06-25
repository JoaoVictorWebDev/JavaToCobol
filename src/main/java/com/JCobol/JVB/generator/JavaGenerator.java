package com.JCobol.JVB.generator;

import com.JCobol.JVB.ast.CobolToJavaVisitor;
import com.JCobol.JVB.converter.CobolVariableConverter;
import com.JCobol.JVB.parser.CobolMethod;
import com.JCobol.JVB.parser.CobolProgram;
import com.JCobol.JVB.parser.CobolVariable;
import org.springframework.stereotype.Component;

@Component
public class JavaGenerator {

    public String generate(CobolProgram program) {
        StringBuilder java = new StringBuilder();

        String rawId = program.getProgramId();
        String className = rawId.substring(0, 1).toUpperCase() + rawId.substring(1).toLowerCase();
        java.append("public class ").append(className).append(" {\n\n");

        for (CobolVariable var : program.getVariables()) {
            java.append("    ").append(CobolVariableConverter.convertVariable(var)).append("\n");
        }

        if (!program.getVariables().isEmpty()) {
            java.append("\n");
        }

        CobolToJavaVisitor visitor = new CobolToJavaVisitor();
        for (CobolMethod method : program.getMethods()) {
            java.append(visitor.visit(method));
            java.append("\n");
        }

        java.append("}\n");

        return java.toString();
    }
}
