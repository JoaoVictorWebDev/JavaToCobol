package com.JCobol.JVB.converter;

public class CobolOutputConverter {

    public static String convertDisplayValue(String displayValue) {
        if (displayValue == null || displayValue.strip().isEmpty()) {
            return "\"\"";
        }

        String trimmed = displayValue.strip();

        if (trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
            return trimmed;
        }

        if (trimmed.contains("\"")) {
            return trimmed;
        }

        if (trimmed.matches("[A-Z][A-Z0-9]*")) {
            return trimmed.toLowerCase();
        }

        if (trimmed.matches("\\d+")) {
            return trimmed;
        }

        return "\"" + trimmed + "\"";
    }
}
