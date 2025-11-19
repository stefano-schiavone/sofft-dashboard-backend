package com.dashboard.SOFFT.Dashboard.controllers;

import lombok.AllArgsConstructor;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.dashboard.SOFFT.Dashboard.model.Message;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IMessageService;

@RestController
@RequestMapping("/api/ai")
@AllArgsConstructor
public class AiController {

    private final SimpMessagingTemplate messagingTemplate;
    private final IMessageService messageService;

    @SuppressWarnings("null")
    @MessageMapping("/chat")
    public void sendMessage(@AuthenticationPrincipal UserDetails user, Message message) {
        String username = user.getUsername();
        Message response = messageService.response(message);

        messagingTemplate.convertAndSendToUser(username, "/queue/messages", response);
    }
}
