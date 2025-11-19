package com.dashboard.SOFFT.Dashboard.controllers;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import com.dashboard.SOFFT.Dashboard.model.Message;

@RestController
@RequestMapping("/api/ai")
@AllArgsConstructor
public class AiController {

    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat")
    public void sendMessage(Message message) {
        messagingTemplate.convertAndSendToUser(message.getRoomId().toString(), "/topic/messages", message);
    }
}
