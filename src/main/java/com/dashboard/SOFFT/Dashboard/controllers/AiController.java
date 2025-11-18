package com.dashboard.SOFFT.Dashboard.controllers;

import org.springframework.ai.chat.ChatClient;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IAiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {
    
    private final IAiService aiService;

    @GetMapping("/ask")
    public AiController ask(@RequestParam String prompt) {
        Tring result= aiService.askAi(prompt);
        return new AiResponse(result);
    }
    record AiResponse(String outpu){}
}
