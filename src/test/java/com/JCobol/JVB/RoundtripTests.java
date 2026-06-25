package com.JCobol.JVB;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class RoundtripTests {

    @Autowired
    private ConverterService converterService;

    @Autowired
    private ReverseConverterService reverseConverterService;

    // ==================== 5.1 Java → COBOL → Java ====================

    @Test
    void testJavaToCobolToJava() {
        String javaSource = """
            public class TestClass {
                private int idade;
                public void check() {
                    if (idade >= 18) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        String javaAgain = reverseConverterService.convert(cobol);

        assertTrue(javaAgain.contains("class Testclass"));
        assertTrue(javaAgain.contains("int idade"));
        assertTrue(javaAgain.contains("if (idade >= 18)"));
    }

    // ==================== 5.2 COBOL → Java → COBOL ====================

    @Test
    void testCobolToJavaToCobol() {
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
        String cobolAgain = converterService.convert(java);

        assertTrue(cobolAgain.contains("IDENTIFICATION DIVISION."));
        assertTrue(cobolAgain.contains("PROGRAM-ID. TESTE."));
        assertTrue(cobolAgain.contains("IF IDADE >= 18"));
        assertTrue(cobolAgain.contains("END-IF"));
    }
}
