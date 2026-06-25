package com.JCobol.JVB.converter;

import com.github.javaparser.ast.expr.*;

public class ConditionConverter {

    public static String convertCondition(Expression expression) {

        if (expression instanceof BinaryExpr binaryExpr) {

            String left =
                    convertCondition(binaryExpr.getLeft());

            String right =
                    convertCondition(binaryExpr.getRight());

            return left + " "
                    + OperatorConverter.convertOperator(binaryExpr.getOperator())
                    + " "
                    + right;
        }

        if (expression instanceof NameExpr nameExpr) {
            return nameExpr.getNameAsString().toUpperCase();
        }

        if (expression instanceof IntegerLiteralExpr integerExpr) {
            return integerExpr.getValue();
        }

        if (expression instanceof StringLiteralExpr stringExpr) {
            return "\"" + stringExpr.getValue() + "\"";
        }

        if (expression instanceof BooleanLiteralExpr boolExpr) {
            return boolExpr.getValue()
                    ? "TRUE"
                    : "FALSE";
        }
        if (expression instanceof NullLiteralExpr) {
            return "NULL";
        }
        return expression.toString();
    }
}
