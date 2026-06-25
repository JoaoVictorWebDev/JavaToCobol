package com.JCobol.JVB;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ReverseConverterController {

    private final ReverseConverterService reverseConverterService;

    public ReverseConverterController(ReverseConverterService reverseConverterService) {
        this.reverseConverterService = reverseConverterService;
    }

    @PostMapping(value = "/reverse", consumes = {"application/json"})
    public ResponseEntity<Map<String, String>> convertJson(@RequestBody Map<String, String> request) {
        String source = request.get("source");
        if (source == null || source.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "COBOL source code is required"));
        }
        try {
            String java = reverseConverterService.convert(source);
            return ResponseEntity.ok(Map.of("java", java));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping(value = "/reverse", consumes = {"text/plain", "*/*"})
    public ResponseEntity<String> convertRaw(@RequestBody String source) {
        if (source == null || source.isEmpty()) {
            return ResponseEntity.badRequest().body("COBOL source code is required");
        }
        try {
            String java = reverseConverterService.convert(source);
            return ResponseEntity.ok(java);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
