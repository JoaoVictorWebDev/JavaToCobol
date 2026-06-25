package com.JCobol.JVB.converter;

import com.github.javaparser.ast.expr.AssignExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.UnaryExpr;

public class LoopConverter {

    public static String convertUpdate(Expression expr) {
        if (expr instanceof UnaryExpr unary) {
            String name = unary.getExpression().toString().toUpperCase();
            if (unary.getOperator() == UnaryExpr.Operator.POSTFIX_INCREMENT || 
                unary.getOperator() == UnaryExpr.Operator.PREFIX_INCREMENT) {
                return "VAR " + name + ", INIT=" + name + "+1";
            } else if (unary.getOperator() == UnaryExpr.Operator.POSTFIX_DECREMENT || 
                       unary.getOperator() == UnaryExpr.Operator.PREFIX_DECREMENT) {
                return "VAR " + name + ", INIT=" + name + "-1";
            }
        } else if (expr instanceof AssignExpr assign) {
            String name = assign.getTarget().toString().toUpperCase();
            String val = ConditionConverter.convertCondition(assign.getValue());
            if (assign.getOperator() == AssignExpr.Operator.PLUS) {
                return "VAR " + name + ", INIT=" + name + "+" + val;
            } else if (assign.getOperator() == AssignExpr.Operator.MINUS) {
                return "VAR " + name + ", INIT=" + name + "-" + val;
            } else {
                return "VAR " + name + ", INIT=" + val;
            }
        }
        return "VAR " + expr.toString().toUpperCase() + ", INIT=" + expr.toString().toUpperCase();
    }
}
