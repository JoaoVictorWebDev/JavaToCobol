package com.JCobol.JVB.converter;

import com.JCobol.JVB.parser.CobolMethod;

public class CobolMethodConverter {

    public static String convertMethodHeader(CobolMethod method) {
        String name = method.getName().toLowerCase();
        return "public static void " + name + "() {";
    }

    public static String convertMethodFooter() {
        return "}";
    }
}
