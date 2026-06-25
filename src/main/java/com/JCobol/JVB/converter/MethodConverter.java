package com.JCobol.JVB.converter;

import com.github.javaparser.ast.body.MethodDeclaration;

public class MethodConverter {

    public static String convertMethodHeader(MethodDeclaration method) {
        return method.getNameAsString().toUpperCase() + ".\n";
    }

    public static String convertMethodFooter(MethodDeclaration method) {
        return "";
    }
}
