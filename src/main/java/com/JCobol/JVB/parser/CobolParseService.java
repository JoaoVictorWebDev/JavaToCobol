package com.JCobol.JVB.parser;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class  CobolParseService {

    private static final Pattern PROGRAM_ID_PATTERN = Pattern.compile("PROGRAM-ID\\s*\\.\\s*(\\S+)\\s*\\.");
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("77\\s+(\\S+)\\s+PIC\\s+([X9])(?:\\((\\d+)\\))?(?:\\s+VALUE\\s+(.+))?\\.");
    private static final Pattern METHOD_PATTERN = Pattern.compile("^(\\S+)\\s*\\.$", Pattern.MULTILINE);
    private static final Pattern VAR_STATEMENT_PATTERN = Pattern.compile("VAR\\s+(\\S+)(?:,\\s*INIT=(.+))?");
    private static final Pattern IF_PATTERN = Pattern.compile("^IF\\s+(.+)$", Pattern.MULTILINE);
    private static final Pattern WHILE_PATTERN = Pattern.compile("^WHILE\\s*\\((.+)\\)$", Pattern.MULTILINE);
    private static final Pattern RETURN_PATTERN = Pattern.compile("^RETURN(?:\\s+(.+))?$", Pattern.MULTILINE);
    private static final Pattern DISPLAY_PATTERN = Pattern.compile("^DISPLAY\\s+(.+)$", Pattern.MULTILINE);

    public CobolProgram parse(String source) {
        CobolProgram program = new CobolProgram();

        parseProgramId(source, program);
        parseVariables(source, program);
        parseMethods(source, program);

        return program;
    }

    private void parseProgramId(String source, CobolProgram program) {
        Matcher matcher = PROGRAM_ID_PATTERN.matcher(source);
        if (matcher.find()) {
            program.setProgramId(matcher.group(1));
        } else {
            program.setProgramId("Main");
        }
    }

    private void parseVariables(String source, CobolProgram program) {
        Matcher matcher = VARIABLE_PATTERN.matcher(source);
        while (matcher.find()) {
            CobolVariable var = new CobolVariable();
            var.setName(matcher.group(1));
            var.setPicType(matcher.group(2));
            var.setPicSize(matcher.group(3));
            var.setValue(matcher.group(4) != null ? matcher.group(4).trim() : null);
            program.addVariable(var);
        }
    }

    private void parseMethods(String source, CobolProgram program) {
        String[] sections = source.split("(?=^\\S+\\s*\\.$)");
        for (String section : sections) {
            section = section.stripLeading();
            if (section.isEmpty()) continue;

            Matcher methodMatcher = METHOD_PATTERN.matcher(section);
            if (methodMatcher.find()) {
                String methodName = methodMatcher.group(1);
                if (methodName.equals("IDENTIFICATION") || methodName.equals("PROGRAM-ID") ||
                    methodName.equals("DATA") || methodName.equals("WORKING-STORAGE") ||
                    methodName.equals("PROCEDURE")) {
                    continue;
                }

                CobolMethod method = new CobolMethod();
                method.setName(methodName);
                parseMethodBody(section, method);
                program.addMethod(method);
            }
        }
    }

    private void parseMethodBody(String section, CobolMethod method) {
        String[] lines = section.split("\n");
        List<String> bodyLines = new ArrayList<>();
        boolean started = false;

        for (String line : lines) {
            String stripped = line.strip();
            if (stripped.isEmpty()) continue;

            if (stripped.endsWith(".") && !started) {
                started = true;
                continue;
            }
            if (started) {
                bodyLines.add(stripped);
            }
        }

        parseStatements(bodyLines, method, 0);
    }

    private void parseStatements(List<String> lines, CobolMethod method, int startIdx) {
        int i = startIdx;
        while (i < lines.size()) {
            String line = lines.get(i);
            CobolStatement stmt = parseLine(line);

            if (stmt != null) {
                if (stmt.getType() == CobolStatement.Type.IF) {
                    i = parseIfBlock(lines, i + 1, stmt);
                    method.addStatement(stmt);
                } else if (stmt.getType() == CobolStatement.Type.WHILE) {
                    i = parseWhileBlock(lines, i + 1, stmt);
                    method.addStatement(stmt);
                } else {
                    method.addStatement(stmt);
                }
            }
            i++;
        }
    }

    private int parseIfBlock(List<String> lines, int startIdx, CobolStatement ifStmt) {
        int i = startIdx;
        CobolStatement elseStmt = null;
        List<CobolStatement> thenChildren = new ArrayList<>();
        List<CobolStatement> elseChildren = new ArrayList<>();

        while (i < lines.size()) {
            String line = lines.get(i);
            String stripped = line.strip();
            if (stripped.endsWith(".")) {
                stripped = stripped.substring(0, stripped.length() - 1).strip();
            }

            if (stripped.equals("ELSE")) {
                elseStmt = new CobolStatement();
                elseStmt.setType(CobolStatement.Type.ELSE);
                i++;
                break;
            } else if (stripped.equals("END-IF")) {
                break;
            } else {
                CobolStatement child = parseLine(stripped);
                if (child != null) {
                    thenChildren.add(child);
                }
            }
            i++;
        }

        if (elseStmt != null) {
            while (i < lines.size()) {
                String stripped = lines.get(i).strip();
                if (stripped.endsWith(".")) {
                    stripped = stripped.substring(0, stripped.length() - 1).strip();
                }
                if (stripped.equals("END-IF")) {
                    break;
                }
                CobolStatement child = parseLine(stripped);
                if (child != null) {
                    elseChildren.add(child);
                }
                i++;
            }
            for (CobolStatement child : elseChildren) {
                ifStmt.addChild(child);
            }
            ifStmt.addChild(elseStmt);
        } else {
            for (CobolStatement child : thenChildren) {
                ifStmt.addChild(child);
            }
        }

        return i;
    }

    private int parseWhileBlock(List<String> lines, int startIdx, CobolStatement whileStmt) {
        int i = startIdx;

        while (i < lines.size()) {
            String stripped = lines.get(i).strip();
            if (stripped.endsWith(".")) {
                stripped = stripped.substring(0, stripped.length() - 1).strip();
            }
            if (stripped.equals("END WHILE")) {
                break;
            }
            CobolStatement child = parseLine(stripped);
            if (child != null) {
                whileStmt.addChild(child);
            }
            i++;
        }

        return i;
    }

    private CobolStatement parseLine(String line) {
        String stripped = line.strip();
        if (stripped.isEmpty()) return null;

        if (stripped.endsWith(".")) {
            stripped = stripped.substring(0, stripped.length() - 1).strip();
        }

        Matcher varMatcher = VAR_STATEMENT_PATTERN.matcher(stripped);
        if (varMatcher.find()) {
            CobolStatement stmt = new CobolStatement();
            stmt.setType(CobolStatement.Type.VAR);
            stmt.setRawLine(stripped);
            stmt.setVariableName(varMatcher.group(1));
            stmt.setAssignmentValue(varMatcher.group(2) != null ? varMatcher.group(2).trim() : null);
            return stmt;
        }

        Matcher ifMatcher = IF_PATTERN.matcher(stripped);
        if (ifMatcher.find()) {
            CobolStatement stmt = new CobolStatement();
            stmt.setType(CobolStatement.Type.IF);
            stmt.setRawLine(stripped);
            stmt.setCondition(ifMatcher.group(1));
            return stmt;
        }

        Matcher whileMatcher = WHILE_PATTERN.matcher(stripped);
        if (whileMatcher.find()) {
            CobolStatement stmt = new CobolStatement();
            stmt.setType(CobolStatement.Type.WHILE);
            stmt.setRawLine(stripped);
            stmt.setCondition(whileMatcher.group(1));
            return stmt;
        }

        Matcher returnMatcher = RETURN_PATTERN.matcher(stripped);
        if (returnMatcher.find()) {
            CobolStatement stmt = new CobolStatement();
            stmt.setType(CobolStatement.Type.RETURN);
            stmt.setRawLine(stripped);
            stmt.setReturnValue(returnMatcher.group(1));
            return stmt;
        }

        Matcher displayMatcher = DISPLAY_PATTERN.matcher(stripped);
        if (displayMatcher.find()) {
            CobolStatement stmt = new CobolStatement();
            stmt.setType(CobolStatement.Type.DISPLAY);
            stmt.setRawLine(stripped);
            stmt.setDisplayValue(displayMatcher.group(1));
            return stmt;
        }

        if (stripped.equals("ELSE")) {
            CobolStatement stmt = new CobolStatement();
            stmt.setType(CobolStatement.Type.ELSE);
            stmt.setRawLine(stripped);
            return stmt;
        }

        if (stripped.equals("END-IF")) {
            CobolStatement stmt = new CobolStatement();
            stmt.setType(CobolStatement.Type.END_IF);
            stmt.setRawLine(stripped);
            return stmt;
        }

        if (stripped.equals("END WHILE")) {
            CobolStatement stmt = new CobolStatement();
            stmt.setType(CobolStatement.Type.END_WHILE);
            stmt.setRawLine(stripped);
            return stmt;
        }

        return null;
    }
}
