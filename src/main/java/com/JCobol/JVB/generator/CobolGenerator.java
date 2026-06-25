package com.JCobol.JVB.generator;

import com.JCobol.JVB.ast.CobolVisitor;
import com.JCobol.JVB.converter.VariableConverter;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.type.Type;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class CobolGenerator {

    public String generate(CompilationUnit unit) {
        StringBuilder cobol = new StringBuilder();

        ClassOrInterfaceDeclaration classDecl = unit.findFirst(ClassOrInterfaceDeclaration.class).orElse(null);
        String programId = classDecl != null ? classDecl.getNameAsString().toUpperCase() : "MAIN";

        cobol.append("IDENTIFICATION DIVISION.\n");
        cobol.append("PROGRAM-ID. ").append(programId).append(".\n\n");

        cobol.append("DATA DIVISION.\n");
        cobol.append("WORKING-STORAGE SECTION.\n");

        List<VariableDeclarator> variables = new ArrayList<>();
        if (classDecl != null) {
            classDecl.findAll(FieldDeclaration.class).forEach(field -> {
                variables.addAll(field.getVariables());
            });
            classDecl.findAll(VariableDeclarator.class).forEach(varDecl -> {
                if (!(varDecl.getParentNode().orElse(null) instanceof FieldDeclaration)) {
                    variables.add(varDecl);
                }
            });
        }

        Set<String> declaredNames = new HashSet<>();
        for (VariableDeclarator varDecl : variables) {
            String name = varDecl.getNameAsString().toUpperCase();
            if (!declaredNames.contains(name)) {
                declaredNames.add(name);
                Type type = varDecl.getType();
                if (varDecl.getParentNode().orElse(null) instanceof FieldDeclaration fd) {
                    type = fd.getElementType();
                }
                String cobolVar = VariableConverter.convertVariable(varDecl, type);
                cobol.append("    ").append(cobolVar).append("\n");
            }
        }

        if (classDecl != null) {
            classDecl.findAll(Parameter.class).forEach(param -> {
                String name = param.getNameAsString().toUpperCase();
                if (!declaredNames.contains(name)) {
                    declaredNames.add(name);
                    String cobolVar = "77 " + name + " " + VariableConverter.convertType(param.getType()) + ".";
                    cobol.append("    ").append(cobolVar).append("\n");
                }
            });
        }

        cobol.append("\n");
        cobol.append("PROCEDURE DIVISION.\n");

        CobolVisitor visitor = new CobolVisitor();
        if (classDecl != null) {
            classDecl.findAll(MethodDeclaration.class).forEach(method -> {
                method.accept(visitor, cobol);
            });
        }

        return cobol.toString();
    }
}
