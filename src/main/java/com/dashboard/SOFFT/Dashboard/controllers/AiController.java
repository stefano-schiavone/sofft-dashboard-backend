package com.dashboard.SOFFT.Dashboard.controllers;

import lombok.AllArgsConstructor;

import java.util.Map;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@AllArgsConstructor
public class AiController {

    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat")
    public void sendMessage(Map<String, String> map) {
        messagingTemplate.convertAndSend("/queue/messages", "hello");
    }
}
