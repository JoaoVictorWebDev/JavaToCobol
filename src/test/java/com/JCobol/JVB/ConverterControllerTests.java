package com.JCobol.JVB;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ConverterControllerTests {

    @Autowired
    private ConverterController controller;

    // ==================== 4.1 Endpoint /api/convert (Java → COBOL) ====================

    @Test
    void testConvertViaJson() {
        String javaSource = """
            public class TestClass {
                private int idade;
                public void check() {
                    if (idade >= 18) {
                    }
                }
            }
            """;
        ResponseEntity<Map<String, String>> response = controller.convertJson(Map.of("source", javaSource));
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("cobol"));
        assertTrue(response.getBody().get("cobol").contains("IDENTIFICATION DIVISION."));
    }

    @Test
    void testConvertViaTextPlain() {
        String javaSource = """
            public class TestClass {
                private int idade;
                public void check() {
                    if (idade >= 18) {
                    }
                }
            }
            """;
        ResponseEntity<String> response = controller.convertRaw(javaSource);
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("IDENTIFICATION DIVISION."));
    }

    @Test
    void testConvertEmptyJson() {
        ResponseEntity<Map<String, String>> response = controller.convertJson(Map.of("source", ""));
        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Source code is required", response.getBody().get("error"));
    }

    @Test
    void testConvertNullSource() {
        ResponseEntity<Map<String, String>> response = controller.convertJson(Map.of());
        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Source code is required", response.getBody().get("error"));
    }

    @Test
    void testConvertInvalidInput() {
        ResponseEntity<Map<String, String>> response = controller.convertJson(Map.of("source", "invalid!!!"));
        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("error"));
    }

    @Test
    void testConvertRawEmpty() {
        ResponseEntity<String> response = controller.convertRaw("");
        assertEquals(400, response.getStatusCode().value());
        assertEquals("Source code is required", response.getBody());
    }

    @Test
    void testConvertRawNull() {
        ResponseEntity<String> response = controller.convertRaw(null);
        assertEquals(400, response.getStatusCode().value());
        assertEquals("Source code is required", response.getBody());
    }
}
