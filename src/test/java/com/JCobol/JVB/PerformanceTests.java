package com.JCobol.JVB;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PerformanceTests {

    @Autowired
    private ConverterService converterService;

    // ==================== 7.1 Arquivo Java grande ====================

    @Test
    void testLargeJavaFile() {
        StringBuilder sb = new StringBuilder();
        sb.append("public class LargeClass {\n");
        for (int i = 0; i < 100; i++) {
            sb.append("    private int var").append(i).append(";\n");
        }
        for (int i = 0; i < 20; i++) {
            sb.append("    public void method").append(i).append("() {\n");
            sb.append("        if (var").append(i).append(" > 0) {\n");
            sb.append("            var").append(i).append(" = var").append(i).append(" + 1;\n");
            sb.append("        }\n");
            sb.append("    }\n");
        }
        sb.append("}\n");

        long startTime = System.currentTimeMillis();
        String cobol = converterService.convert(sb.toString());
        long elapsed = System.currentTimeMillis() - startTime;

        assertNotNull(cobol);
        assertTrue(elapsed < 5000, "Conversão deve completar em menos de 5 segundos. Tempo: " + elapsed + "ms");
    }

    // ==================== 7.2 Requisições concorrentes ====================

    @Test
    void testConcurrentRequests() throws Exception {
        int threadCount = 10;
        Thread[] threads = new Thread[threadCount];
        boolean[] results = new boolean[threadCount];

        String javaSource = """
            public class ConcurrentTest {
                private int x;
                public void check() {
                    if (x > 0) {
                    }
                }
            }
            """;

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    String cobol = converterService.convert(javaSource);
                    results[index] = cobol != null && cobol.contains("IDENTIFICATION DIVISION.");
                } catch (Exception e) {
                    results[index] = false;
                }
            });
        }

        for (Thread t : threads) {
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }

        for (int i = 0; i < threadCount; i++) {
            assertTrue(results[i], "Requisição " + i + " falhou");
        }
    }
}
