package com.JCobol.JVB.converter;

import java.util.Map;

public class CobolConditionConverter {

    private static final Map<String, String> OPERATORS = Map.of(
            "=", "==",
            "<>", "!=",
            ">", ">",
            ">=", ">=",
            "<", "<",
            "<=", "<=",
            "AND", "&&",
            "OR", "||"
    );

    public static String convertCondition(String condition) {
        if (condition == null || condition.strip().isEmpty()) {
            return "true";
        }

        String trimmed = condition.strip();
        if (trimmed.equalsIgnoreCase("TRUE")) {
            return "true";
        }
        if (trimmed.equalsIgnoreCase("FALSE")) {
            return "false";
        }

        String result = trimmed;

        result = result.replaceAll("\\bAND\\b", "&&");
        result = result.replaceAll("\\bOR\\b", "||");

        result = result.replace("<>", "%%NE%%");
        result = result.replace("<=", "%%LE%%");
        result = result.replace(">=", "%%GE%%");

        result = result.replace("=", "==");

        result = result.replace("%%NE%%", "!=");
        result = result.replace("%%LE%%", "<=");
        result = result.replace("%%GE%%", ">=");

        String[] parts = result.split("\\s+");
        if (parts.length == 3) {
            return parts[0].toLowerCase() + " " + parts[1] + " " + parts[2].toLowerCase();
        }

        return result.toLowerCase();
    }
}
