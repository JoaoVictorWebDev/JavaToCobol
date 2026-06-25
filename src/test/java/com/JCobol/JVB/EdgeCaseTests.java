package com.JCobol.JVB;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EdgeCaseTests {

    @Autowired
    private ConverterService converterService;

    @Autowired
    private ReverseConverterService reverseConverterService;

    // ==================== 6.1 Código Java sem classe ====================

    @Test
    void testJavaCodeWithoutClass() {
        String javaSource = "int x = 5;";
        assertThrows(Exception.class, () -> converterService.convert(javaSource));
    }

    // ==================== 6.2 Código COBOL sem PROGRAM-ID ====================

    @Test
    void testCobolWithoutProgramId() {
        String cobolSource = """
            IDENTIFICATION DIVISION.
            DATA DIVISION.
            WORKING-STORAGE SECTION.
            77 X PIC 9(9).
            PROCEDURE DIVISION.
            """;
        assertDoesNotThrow(() -> reverseConverterService.convert(cobolSource));
    }

    // ==================== 6.3 Java com múltiplas classes ====================

    @Test
    void testJavaWithMultipleClasses() {
        String javaSource = """
            public class FirstClass {
                private int x;
            }
            public class SecondClass {
                private int y;
            }
            """;
        assertDoesNotThrow(() -> converterService.convert(javaSource));
    }

    // ==================== 6.4 Strings com caracteres especiais ====================

    @Test
    void testSpecialCharactersInString() {
        String javaSource = """
            public class TestClass {
                private String msg = "Olá, mundo! café";
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("MSG PIC X(255) VALUE \"Olá, mundo! café\"."));
    }

    // ==================== 6.5 Operadores encadeados ====================

    @Test
    void testChainedOperators() {
        String javaSource = """
            public class TestClass {
                private int a;
                private int b;
                private int c;
                private int d;
                private int e;
                private int f;
                public void check() {
                    if (a > b && c < d && e == f) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("IF A > B AND C < D AND E = F"));
    }

    // ==================== 6.6 Loops aninhados ====================

    @Test
    void testNestedLoops() {
        String javaSource = """
            public class TestClass {
                public void run() {
                    for (int i = 0; i < 5; i++) {
                        for (int j = 0; j < 5; j++) {
                        }
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("WHILE (I < 5)"));
        assertTrue(cobol.contains("WHILE (J < 5)"));
        assertTrue(cobol.contains("END WHILE"));
    }

    // ==================== 6.7 if dentro de if ====================

    @Test
    void testNestedIf() {
        String javaSource = """
            public class TestClass {
                private int x;
                private int y;
                public void check() {
                    if (x > 0) {
                        if (y > 0) {
                        }
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("IF X > 0"));
        assertTrue(cobol.contains("IF Y > 0"));
    }

    // ==================== 6.8 Variável com nome reservado COBOL ====================

    @Test
    void testReservedWordAsVariableName() {
        String javaSource = """
            public class TestClass {
                private int DATA;
            }
            """;
        assertDoesNotThrow(() -> converterService.convert(javaSource));
    }

    // ==================== 6.9 Números negativos ====================

    @Test
    void testNegativeNumbers() {
        String javaSource = """
            public class TestClass {
                private int x = -5;
            }
            """;
        assertDoesNotThrow(() -> converterService.convert(javaSource));
    }

    // ==================== 6.10 Input nulo (API) ====================

    @Test
    void testNullInput() {
        assertThrows(Exception.class, () -> converterService.convert(null));
    }
}
