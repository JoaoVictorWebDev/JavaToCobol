package com.JCobol.JVB;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class CobolToJavaTests {

    @Autowired
    private ReverseConverterService reverseConverterService;

    // ==================== 3.1 Estrutura e Contexto ====================

    @Test
    void testReverseContextLoads() {
        assertNotNull(reverseConverterService);
    }

    // ==================== 3.2 Declarações COBOL ====================

    @Test
    void testProgramId() {
        String cobolSource = """
            IDENTIFICATION DIVISION.
            PROGRAM-ID. TESTE.
            DATA DIVISION.
            WORKING-STORAGE SECTION.
            PROCEDURE DIVISION.
            """;
        String java = reverseConverterService.convert(cobolSource);
        assertTrue(java.contains("class Teste"));
        assertTrue(java.contains("public class Teste"));
    }

    @Test
    void testVariablePic9() {
        String cobolSource = """
            IDENTIFICATION DIVISION.
            PROGRAM-ID. TESTE.
            DATA DIVISION.
            WORKING-STORAGE SECTION.
            77 IDADE PIC 9(9).
            PROCEDURE DIVISION.
            """;
        String java = reverseConverterService.convert(cobolSource);
        assertTrue(java.contains("int idade;"));
    }

    @Test
    void testVariablePicX() {
        String cobolSource = """
            IDENTIFICATION DIVISION.
            PROGRAM-ID. TESTE.
            DATA DIVISION.
            WORKING-STORAGE SECTION.
            77 NOME PIC X(255).
            PROCEDURE DIVISION.
            """;
        String java = reverseConverterService.convert(cobolSource);
        assertTrue(java.contains("String nome;"));
    }

    @Test
    void testVariableWithValue() {
        String cobolSource = """
            IDENTIFICATION DIVISION.
            PROGRAM-ID. TESTE.
            DATA DIVISION.
            WORKING-STORAGE SECTION.
            77 IDADE PIC 9(9) VALUE 25.
            PROCEDURE DIVISION.
            """;
        String java = reverseConverterService.convert(cobolSource);
        assertTrue(java.contains("int idade = 25;"));
    }

    // ==================== 3.3 Estruturas de Controle COBOL ====================

    @Test
    void testIfSimple() {
        String cobolSource = """
            IDENTIFICATION DIVISION.
            PROGRAM-ID. TESTE.
            DATA DIVISION.
            WORKING-STORAGE SECTION.
            77 IDADE PIC 9(9).
            PROCEDURE DIVISION.
            CHECK.
            IF IDADE >= 18
            END-IF.
            """;
        String java = reverseConverterService.convert(cobolSource);
        assertTrue(java.contains("if (idade >= 18)"));
        assertTrue(java.contains("}"));
    }

    @Test
    void testIfElse() {
        String cobolSource = """
            IDENTIFICATION DIVISION.
            PROGRAM-ID. TESTE.
            DATA DIVISION.
            WORKING-STORAGE SECTION.
            77 X PIC 9(9).
            PROCEDURE DIVISION.
            CHECK.
            IF X < 50
            ELSE
            END-IF.
            """;
        String java = reverseConverterService.convert(cobolSource);
        assertTrue(java.contains("if (x < 50)"));
        assertTrue(java.contains("} else {"));
    }

    @Test
    void testWhile() {
        String cobolSource = """
            IDENTIFICATION DIVISION.
            PROGRAM-ID. TESTE.
            DATA DIVISION.
            WORKING-STORAGE SECTION.
            77 I PIC 9(9).
            PROCEDURE DIVISION.
            RUN.
            WHILE (I < 100)
            END WHILE.
            """;
        String java = reverseConverterService.convert(cobolSource);
        assertTrue(java.contains("while (i < 100)"));
    }

    @Test
    void testVarAssignment() {
        String cobolSource = """
            IDENTIFICATION DIVISION.
            PROGRAM-ID. TESTE.
            DATA DIVISION.
            WORKING-STORAGE SECTION.
            77 SCORE PIC 9(9).
            PROCEDURE DIVISION.
            CHECK.
            VAR SCORE, INIT=SCORE + 5
            """;
        String java = reverseConverterService.convert(cobolSource);
        System.out.println("=== DEBUG testVarAssignment ===");
        System.out.println(java);
        System.out.println("=== END DEBUG ===");
        assertTrue(java.contains("score = score + 5;"));
    }

    @Test
    void testReturn() {
        String cobolSource = """
            IDENTIFICATION DIVISION.
            PROGRAM-ID. TESTE.
            DATA DIVISION.
            WORKING-STORAGE SECTION.
            PROCEDURE DIVISION.
            CALCULATE.
            RETURN 0
            """;
        String java = reverseConverterService.convert(cobolSource);
        assertTrue(java.contains("return 0;"));
    }

    @Test
    void testDisplay() {
        String cobolSource = """
            IDENTIFICATION DIVISION.
            PROGRAM-ID. TESTE.
            DATA DIVISION.
            WORKING-STORAGE SECTION.
            PROCEDURE DIVISION.
            HELLO.
            DISPLAY "Hello"
            """;
        String java = reverseConverterService.convert(cobolSource);
        assertTrue(java.contains("System.out.println(\"Hello\");"));
    }

    // ==================== 3.4 Métodos COBOL ====================

    @Test
    void testProcedureDivisionMethod() {
        String cobolSource = """
            IDENTIFICATION DIVISION.
            PROGRAM-ID. TESTE.
            DATA DIVISION.
            WORKING-STORAGE SECTION.
            PROCEDURE DIVISION.
            CHECK.
            DISPLAY "Hello"
            """;
        String java = reverseConverterService.convert(cobolSource);
        assertTrue(java.contains("public static void check()"));
    }
}
