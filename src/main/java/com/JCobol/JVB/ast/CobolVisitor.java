package com.JCobol.JVB.ast;

import com.JCobol.JVB.converter.*;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.AssignExpr;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import com.github.javaparser.ast.stmt.*;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

public class CobolVisitor extends VoidVisitorAdapter<StringBuilder> {

    private int indentLevel = 1;

    private void appendIndent(StringBuilder out) {
        out.append("    ".repeat(indentLevel));
    }

    @Override
    public void visit(MethodDeclaration n, StringBuilder out) {
        out.append(MethodConverter.convertMethodHeader(n));
        indentLevel++;
        if (n.getBody().isPresent()) {
            n.getBody().get().accept(this, out);
        }
        indentLevel--;
        out.append(MethodConverter.convertMethodFooter(n));
    }

    @Override
    public void visit(BlockStmt n, StringBuilder out) {
        for (Statement stmt : n.getStatements()) {
            stmt.accept(this, out);
        }
    }

    @Override
    public void visit(IfStmt n, StringBuilder out) {
        appendIndent(out);
        out.append("IF ");
        out.append(ConditionConverter.convertCondition(n.getCondition()));
        out.append("\n");
        
        indentLevel++;
        n.getThenStmt().accept(this, out);
        indentLevel--;
        
        if (n.getElseStmt().isPresent()) {
            appendIndent(out);
            out.append("ELSE\n");
            indentLevel++;
            n.getElseStmt().get().accept(this, out);
            indentLevel--;
        }
        
        appendIndent(out);
        out.append("END-IF\n");
    }

    @Override
    public void visit(WhileStmt n, StringBuilder out) {
        appendIndent(out);
        out.append("WHILE (");
        out.append(ConditionConverter.convertCondition(n.getCondition()));
        out.append(")\n");
        
        indentLevel++;
        n.getBody().accept(this, out);
        indentLevel--;
        
        appendIndent(out);
        out.append("END WHILE\n");
    }

    @Override
    public void visit(ForStmt n, StringBuilder out) {
        // First print loop initializations before the WHILE statement
        for (var init : n.getInitialization()) {
            if (init.isVariableDeclarationExpr()) {
                VariableDeclarationExpr vde = init.asVariableDeclarationExpr();
                for (var var : vde.getVariables()) {
                    if (var.getInitializer().isPresent()) {
                        appendIndent(out);
                        String name = var.getNameAsString().toUpperCase();
                        String val = ConditionConverter.convertCondition(var.getInitializer().get());
                        out.append("VAR ").append(name).append(", INIT=").append(val).append("\n");
                    }
                }
            } else if (init.isAssignExpr()) {
                AssignExpr assign = init.asAssignExpr();
                appendIndent(out);
                String name = assign.getTarget().toString().toUpperCase();
                String val = ConditionConverter.convertCondition(assign.getValue());
                out.append("VAR ").append(name).append(", INIT=").append(val).append("\n");
            }
        }

        appendIndent(out);
        out.append("WHILE (");
        if (n.getCompare().isPresent()) {
            out.append(ConditionConverter.convertCondition(n.getCompare().get()));
        } else {
            out.append("TRUE");
        }
        out.append(")\n");
        
        indentLevel++;
        n.getBody().accept(this, out);
        
        for (var update : n.getUpdate()) {
            appendIndent(out);
            out.append(LoopConverter.convertUpdate(update)).append("\n");
        }
        indentLevel--;
        
        appendIndent(out);
        out.append("END WHILE\n");
    }

    @Override
    public void visit(ForEachStmt n, StringBuilder out) {
        appendIndent(out);
        String item = n.getVariable().getVariables().get(0).getNameAsString().toUpperCase();
        String coll = n.getIterable().toString().toUpperCase();
        out.append("WHILE (").append(item).append(" IN ").append(coll).append(")\n");
        
        indentLevel++;
        n.getBody().accept(this, out);
        indentLevel--;
        
        appendIndent(out);
        out.append("END WHILE\n");
    }

    @Override
    public void visit(ExpressionStmt n, StringBuilder out) {
        if (n.getExpression().isAssignExpr()) {
            AssignExpr assign = n.getExpression().asAssignExpr();
            appendIndent(out);
            String target = assign.getTarget().toString().toUpperCase();
            String value = ConditionConverter.convertCondition(assign.getValue());
            if (assign.getOperator() == AssignExpr.Operator.PLUS) {
                out.append("VAR ").append(target).append(", INIT=").append(target).append("+").append(value).append("\n");
            } else if (assign.getOperator() == AssignExpr.Operator.MINUS) {
                out.append("VAR ").append(target).append(", INIT=").append(target).append("-").append(value).append("\n");
            } else {
                out.append("VAR ").append(target).append(", INIT=").append(value).append("\n");
            }
        } else if (n.getExpression().isVariableDeclarationExpr()) {
            VariableDeclarationExpr varDecl = n.getExpression().asVariableDeclarationExpr();
            for (var var : varDecl.getVariables()) {
                if (var.getInitializer().isPresent()) {
                    appendIndent(out);
                    String target = var.getNameAsString().toUpperCase();
                    String value = ConditionConverter.convertCondition(var.getInitializer().get());
                    out.append("VAR ").append(target).append(", INIT=").append(value).append("\n");
                }
            }
        }
    }

    @Override
    public void visit(ReturnStmt n, StringBuilder out) {
        appendIndent(out);
        out.append("RETURN");
        if (n.getExpression().isPresent()) {
            out.append(" ").append(ConditionConverter.convertCondition(n.getExpression().get()));
        }
        out.append("\n");
    }
}