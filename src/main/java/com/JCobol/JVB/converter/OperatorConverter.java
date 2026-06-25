package com.JCobol.JVB.converter;

import com.github.javaparser.ast.expr.BinaryExpr;

public class OperatorConverter {

    public static String convertOperator(BinaryExpr.Operator operator){
        return switch (operator){

            case EQUALS -> "=" ;
            case NOT_EQUALS -> "<>";
            case GREATER -> ">";
            case GREATER_EQUALS -> ">=";
            case LESS -> "<";
            case LESS_EQUALS -> "<=";
            case AND -> "AND";
            case OR -> "OR";
            case PLUS-> "+";
            case MINUS -> "-";
            case MULTIPLY -> "*";
            case DIVIDE -> "/";

            default ->
                    throw new UnsupportedOperationException(
                            "Operador não suportado: " + operator
                    );
        };
    }
}
