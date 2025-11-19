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
    public AiResponse ask(@RequestParam String prompt) 
    {
        String result= aiService.askAi(prompt);
        return new AiResponse(result);
    }
    public record AiResponse(String output){}
}
