package com.JCobol.JVB;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class JvbApplicationTests {

    @Autowired
    private ConverterService converterService;

    @Test
    void contextLoads() {
        assertNotNull(converterService);
    }

    @Test
    void testIfStatementConversion() {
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
        System.err.println("=== testIfStatementConversion ===");
        System.err.println(cobol);
        
        assertTrue(cobol.contains("IDENTIFICATION DIVISION."));
        assertTrue(cobol.contains("PROGRAM-ID. TESTCLASS."));
        assertTrue(cobol.contains("77 IDADE PIC 9(9)."));
        assertTrue(cobol.contains("CHECK."));
        assertTrue(cobol.contains("IF IDADE >= 18"));
        assertTrue(cobol.contains("END-IF"));
    }

    @Test
    void testIfElseStatementConversion() {
        String javaSource = """
            public class TestClass {
                private int score;
                public void check() {
                    if (score < 50) {
                        score = score + 5;
                    } else {
                        score = 100;
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        System.err.println("=== testIfElseStatementConversion ===");
        System.err.println(cobol);
        
        assertTrue(cobol.contains("77 SCORE PIC 9(9)."));
        assertTrue(cobol.contains("IF SCORE < 50"));
        assertTrue(cobol.contains("VAR SCORE, INIT=SCORE + 5"));
        assertTrue(cobol.contains("ELSE"));
        assertTrue(cobol.contains("VAR SCORE, INIT=100"));
        assertTrue(cobol.contains("END-IF"));
    }

    @Test
    void testWhileStatementConversion() {
        String javaSource = """
            public class TestClass {
                private int i;
                public void run() {
                    while (i < 100) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        System.err.println("=== testWhileStatementConversion ===");
        System.err.println(cobol);
        
        assertTrue(cobol.contains("WHILE (I < 100)"));
        assertTrue(cobol.contains("END WHILE"));
    }

    @Test
    void testForStatementConversion() {
        String javaSource = """
            public class TestClass {
                public void run() {
                    for (int i = 0; i < 10; i++) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        System.err.println("=== testForStatementConversion ===");
        System.err.println(cobol);
        
        assertTrue(cobol.contains("77 I PIC 9(9) VALUE 0."));
        assertTrue(cobol.contains("VAR I, INIT=0"));
        assertTrue(cobol.contains("WHILE (I < 10)"));
        assertTrue(cobol.contains("VAR I, INIT=I+1"));
        assertTrue(cobol.contains("END WHILE"));
    }

    @Test
    void testTypesAndInitializers() {
        String javaSource = """
            public class User {
                private int age = 25;
                private long salary = 50000L;
                private String name = "John";
                private boolean active = true;
            }
            """;
        String cobol = converterService.convert(javaSource);
        System.err.println("=== testTypesAndInitializers ===");
        System.err.println(cobol);
        
        assertTrue(cobol.contains("77 AGE PIC 9(9) VALUE 25."));
        assertTrue(cobol.contains("77 SALARY PIC 9(18) VALUE 50000."));
        assertTrue(cobol.contains("77 NAME PIC X(255) VALUE \"John\"."));
        assertTrue(cobol.contains("77 ACTIVE PIC X(5) VALUE \"TRUE\"."));
    }

    @Test
    void testNullLiteralConversion() {
        String javaSource = """
            public class TestClass {
                private String data;
                public void check() {
                    if (data == null) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        System.err.println("=== testNullLiteralConversion ===");
        System.err.println(cobol);
        
        assertTrue(cobol.contains("IF DATA = NULL"));
    }
}
