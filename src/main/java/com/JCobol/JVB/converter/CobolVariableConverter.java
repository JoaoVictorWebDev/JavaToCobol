package com.JCobol.JVB.converter;

import com.JCobol.JVB.parser.CobolVariable;

import java.util.Map;

public class CobolVariableConverter {

    private static final Map<String, String> TYPE_MAPPING = Map.of(
            "X", "String",
            "9", "int"
    );

    public static String convertVariable(CobolVariable variable) {
        String javaType = convertType(variable.getPicType(), variable.getPicSize());
        String name = variable.getName().toLowerCase();

        StringBuilder sb = new StringBuilder();
        sb.append(javaType).append(" ").append(name);

        if (variable.getValue() != null) {
            sb.append(" = ").append(convertValue(variable.getValue(), javaType));
        }

        sb.append(";");
        return sb.toString();
    }

    public static String convertType(String picType, String picSize) {
        if (picType == null) return "String";

        if (picType.equals("X")) {
            return "String";
        } else if (picType.equals("9")) {
            if (picSize != null) {
                int size = Integer.parseInt(picSize);
                if (size > 9) {
                    return "long";
                }
            }
            return "int";
        }

        return "String";
    }

    public static String convertValue(String cobolValue, String javaType) {
        String trimmed = cobolValue.strip();

        if (javaType.equals("String")) {
            if (trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
                return trimmed;
            }
            return "\"" + trimmed + "\"";
        }

        if (trimmed.equalsIgnoreCase("TRUE")) {
            return "true";
        }
        if (trimmed.equalsIgnoreCase("FALSE")) {
            return "false";
        }

        if (trimmed.endsWith("L") || trimmed.endsWith("l")) {
            return trimmed.substring(0, trimmed.length() - 1);
        }

        return trimmed;
    }
}
