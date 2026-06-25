package com.JCobol.JVB.converter;

import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.type.Type;

public class VariableConverter {

    public static String convertVariable(VariableDeclarator varDecl, Type type) {
        String name = varDecl.getNameAsString().toUpperCase();
        String cobolType = convertType(type);
        
        StringBuilder sb = new StringBuilder();
        sb.append("77 ").append(name).append(" ").append(cobolType);
        
        if (varDecl.getInitializer().isPresent()) {
            var initializer = varDecl.getInitializer().get();
            if (initializer.isIntegerLiteralExpr()) {
                String val = initializer.asIntegerLiteralExpr().getValue();
                if (val.endsWith("L") || val.endsWith("l")) {
                    val = val.substring(0, val.length() - 1);
                }
                sb.append(" VALUE ").append(val);
            } else if (initializer.isLongLiteralExpr()) {
                String val = initializer.asLongLiteralExpr().getValue();
                if (val.endsWith("L") || val.endsWith("l")) {
                    val = val.substring(0, val.length() - 1);
                }
                sb.append(" VALUE ").append(val);
            } else if (initializer.isStringLiteralExpr()) {
                sb.append(" VALUE \"").append(initializer.asStringLiteralExpr().getValue()).append("\"");
            } else if (initializer.isBooleanLiteralExpr()) {
                sb.append(" VALUE \"").append(initializer.asBooleanLiteralExpr().getValue() ? "TRUE" : "FALSE").append("\"");
            }
        }
        sb.append(".");
        return sb.toString();
    }

    public static String convertType(Type type) {
        String typeStr = type.asString();
        return switch (typeStr) {
            case "int" -> "PIC 9(9)";
            case "long" -> "PIC 9(18)";
            case "String" -> "PIC X(255)";
            case "boolean" -> "PIC X(5)";
            default -> "PIC X(255)";
        };
    }
}
