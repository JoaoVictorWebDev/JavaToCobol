package com.JCobol.JVB;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class JavaToCobolTests {

    @Autowired
    private ConverterService converterService;

    // ==================== 2.1 Estrutura e Contexto ====================

    @Test
    void testContextLoads() {
        assertNotNull(converterService);
    }

    // ==================== 2.2 Declarações e Tipos ====================

    @Test
    void testIntType() {
        String javaSource = """
            public class TestClass {
                private int idade;
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("77 IDADE PIC 9(9)."));
    }

    @Test
    void testIntTypeWithValue() {
        String javaSource = """
            public class TestClass {
                private int age = 25;
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("77 AGE PIC 9(9) VALUE 25."));
    }

    @Test
    void testLongType() {
        String javaSource = """
            public class TestClass {
                private long salary = 50000L;
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("77 SALARY PIC 9(18) VALUE 50000."));
    }

    @Test
    void testStringType() {
        String javaSource = """
            public class TestClass {
                private String name = "John";
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("77 NAME PIC X(255) VALUE \"John\"."));
    }

    @Test
    void testBooleanType() {
        String javaSource = """
            public class TestClass {
                private boolean active = true;
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("77 ACTIVE PIC X(5) VALUE \"TRUE\"."));
    }

    @Test
    void testVariableWithoutInitializer() {
        String javaSource = """
            public class TestClass {
                private int x;
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("77 X PIC 9(9)."));
    }

    // ==================== 2.3 Estruturas de Controle ====================

    @Test
    void testIfSimple() {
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
        assertTrue(cobol.contains("IF IDADE >= 18"));
        assertTrue(cobol.contains("END-IF"));
    }

    @Test
    void testIfElse() {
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
        assertTrue(cobol.contains("IF SCORE < 50"));
        assertTrue(cobol.contains("ELSE"));
        assertTrue(cobol.contains("END-IF"));
    }

    @Test
    void testWhile() {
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
        assertTrue(cobol.contains("WHILE (I < 100)"));
        assertTrue(cobol.contains("END WHILE"));
    }

    @Test
    void testFor() {
        String javaSource = """
            public class TestClass {
                public void run() {
                    for (int i = 0; i < 10; i++) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("77 I PIC 9(9) VALUE 0."));
        assertTrue(cobol.contains("VAR I, INIT=0"));
        assertTrue(cobol.contains("WHILE (I < 10)"));
        assertTrue(cobol.contains("VAR I, INIT=I+1"));
        assertTrue(cobol.contains("END WHILE"));
    }

    @Test
    void testIfWithAnd() {
        String javaSource = """
            public class TestClass {
                private int a;
                private int b;
                public void check() {
                    if (a > 0 && b < 10) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("IF A > 0 AND B < 10"));
        assertTrue(cobol.contains("END-IF"));
    }

    @Test
    void testIfWithOr() {
        String javaSource = """
            public class TestClass {
                private int x;
                public void check() {
                    if (x == 1 || x == 2) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("IF X = 1 OR X = 2"));
        assertTrue(cobol.contains("END-IF"));
    }

    // ==================== 2.4 Literais e Expressões ====================

    @Test
    void testNullLiteral() {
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
        assertTrue(cobol.contains("IF DATA = NULL"));
    }

    @Test
    void testIntegerLiteral() {
        String javaSource = """
            public class TestClass {
                private int x;
                public void run() {
                    x = 42;
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("VAR X, INIT=42"));
    }

    @Test
    void testStringLiteral() {
        String javaSource = """
            public class TestClass {
                private String x;
                public void run() {
                    x = "hello";
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("VAR X, INIT=\"hello\""));
    }

    @Test
    void testArithmeticExpression() {
        String javaSource = """
            public class TestClass {
                private int x;
                private int a;
                private int b;
                public void run() {
                    x = a + b * 2;
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("VAR X, INIT=A + B * 2"));
    }

    // ==================== 2.5 Operadores ====================

    @Test
    void testOperatorEquals() {
        String javaSource = """
            public class TestClass {
                private int x;
                public void check() {
                    if (x == 5) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("IF X = 5"));
    }

    @Test
    void testOperatorNotEquals() {
        String javaSource = """
            public class TestClass {
                private int x;
                public void check() {
                    if (x != 5) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("IF X <> 5"));
    }

    @Test
    void testOperatorGreater() {
        String javaSource = """
            public class TestClass {
                private int x;
                public void check() {
                    if (x > 5) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("IF X > 5"));
    }

    @Test
    void testOperatorGreaterEquals() {
        String javaSource = """
            public class TestClass {
                private int x;
                public void check() {
                    if (x >= 5) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("IF X >= 5"));
    }

    @Test
    void testOperatorLess() {
        String javaSource = """
            public class TestClass {
                private int x;
                public void check() {
                    if (x < 5) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("IF X < 5"));
    }

    @Test
    void testOperatorLessEquals() {
        String javaSource = """
            public class TestClass {
                private int x;
                public void check() {
                    if (x <= 5) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("IF X <= 5"));
    }

    @Test
    void testOperatorAnd() {
        String javaSource = """
            public class TestClass {
                private int a;
                private int b;
                public void check() {
                    if (a > 0 && b > 0) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("IF A > 0 AND B > 0"));
    }

    @Test
    void testOperatorOr() {
        String javaSource = """
            public class TestClass {
                private int a;
                private int b;
                public void check() {
                    if (a > 0 || b > 0) {
                    }
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("IF A > 0 OR B > 0"));
    }

    @Test
    void testOperatorPlus() {
        String javaSource = """
            public class TestClass {
                private int x;
                private int a;
                private int b;
                public void run() {
                    x = a + b;
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("VAR X, INIT=A + B"));
    }

    @Test
    void testOperatorMinus() {
        String javaSource = """
            public class TestClass {
                private int x;
                private int a;
                private int b;
                public void run() {
                    x = a - b;
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("VAR X, INIT=A - B"));
    }

    @Test
    void testOperatorMultiply() {
        String javaSource = """
            public class TestClass {
                private int x;
                private int a;
                private int b;
                public void run() {
                    x = a * b;
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("VAR X, INIT=A * B"));
    }

    @Test
    void testOperatorDivide() {
        String javaSource = """
            public class TestClass {
                private int x;
                private int a;
                private int b;
                public void run() {
                    x = a / b;
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("VAR X, INIT=A / B"));
    }

    // ==================== 2.6 Métodos ====================

    @Test
    void testVoidMethod() {
        String javaSource = """
            public class TestClass {
                public void check() {
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("CHECK."));
        assertTrue(cobol.contains("PROCEDURE DIVISION."));
    }

    @Test
    void testMethodWithReturn() {
        String javaSource = """
            public class TestClass {
                public int calculate() {
                    return 0;
                }
            }
            """;
        String cobol = converterService.convert(javaSource);
        assertTrue(cobol.contains("CALCULATE."));
        assertTrue(cobol.contains("RETURN 0"));
    }
}
