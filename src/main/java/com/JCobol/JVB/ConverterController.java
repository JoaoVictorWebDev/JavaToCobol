package com.JCobol.JVB;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ConverterController {

    private final ConverterService converterService;

    public ConverterController(ConverterService converterService) {
        this.converterService = converterService;
    }

    @PostMapping(value = "/convert", consumes = {"application/json"})
    public ResponseEntity<Map<String, String>> convertJson(@RequestBody Map<String, String> request) {
        String source = request.get("source");
        if (source == null || source.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Source code is required"));
        }
        try {
            String cobol = converterService.convert(source);
            return ResponseEntity.ok(Map.of("cobol", cobol));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping(value = "/convert", consumes = {"text/plain", "*/*"})
    public ResponseEntity<String> convertRaw(@RequestBody String source) {
        if (source == null || source.isEmpty()) {
            return ResponseEntity.badRequest().body("Source code is required");
        }
        try {
            String cobol = converterService.convert(source);
            return ResponseEntity.ok(cobol);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
