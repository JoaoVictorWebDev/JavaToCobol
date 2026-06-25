package com.JCobol.JVB;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ReverseConverterControllerTests {

    @Autowired
    private ReverseConverterController controller;

    // ==================== 4.2 Endpoint /api/reverse (COBOL → Java) ====================

    @Test
    void testReverseViaJson() {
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
        ResponseEntity<Map<String, String>> response = controller.convertJson(Map.of("source", cobolSource));
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("java"));
        assertTrue(response.getBody().get("java").contains("class Teste"));
    }

    @Test
    void testReverseViaTextPlain() {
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
        ResponseEntity<String> response = controller.convertRaw(cobolSource);
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("class Teste"));
    }

    @Test
    void testReverseEmptyJson() {
        ResponseEntity<Map<String, String>> response = controller.convertJson(Map.of("source", ""));
        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("COBOL source code is required", response.getBody().get("error"));
    }

    @Test
    void testReverseNullSource() {
        ResponseEntity<Map<String, String>> response = controller.convertJson(Map.of());
        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("COBOL source code is required", response.getBody().get("error"));
    }

    @Test
    void testReverseRawEmpty() {
        ResponseEntity<String> response = controller.convertRaw("");
        assertEquals(400, response.getStatusCode().value());
        assertEquals("COBOL source code is required", response.getBody());
    }

    @Test
    void testReverseRawNull() {
        ResponseEntity<String> response = controller.convertRaw(null);
        assertEquals(400, response.getStatusCode().value());
        assertEquals("COBOL source code is required", response.getBody());
    }
}
