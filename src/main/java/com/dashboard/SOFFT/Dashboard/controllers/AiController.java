package com.dashboard.SOFFT.Dashboard.controllers;

import com.dashboard.SOFFT.Dashboard.dto.OctoberSalesData;   
import com.dashboard.SOFFT.Dashboard.services.interfaces.IAiService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final IAiService aiService;

    @GetMapping("/ask")
    public ResponseEntity<?> ask(@RequestParam String prompt) {
        try {
            if (prompt == null || prompt.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new ErrorResponse("Prompt cannot be empty"));
            }

            String output = aiService.askAi(prompt);
            return ResponseEntity.ok(new AiResponse(output));

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ErrorResponse("AI service unavailable: " + e.getMessage()));
        }
    }

    @GetMapping("/ask/october-summary")
    public ResponseEntity<?> getOctoberSalesSummary() {
        try {
            String output = aiService.getOctoberSalesSummary();
            return ResponseEntity.ok(new AiResponse(output));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ErrorResponse("Failed to generate October summary: " + e.getMessage()));
        }
    }

    @GetMapping("/october-data")
    public OctoberSalesData getOctoberData() {
        return new OctoberSalesData();
    }

    public record AiResponse(String output) {}
    public record ErrorResponse(String error) {}
}
