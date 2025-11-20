package com.dashboard.SOFFT.Dashboard.controllers;

import lombok.AllArgsConstructor;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.dashboard.SOFFT.Dashboard.dto.MessageDTO;
import com.dashboard.SOFFT.Dashboard.model.Message;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IAiService;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IMessageService;

@RestController
@RequestMapping("/api/ai")
@AllArgsConstructor
public class AiController {

    private final SimpMessagingTemplate messagingTemplate;
    private final IMessageService messageService;
    private final IAiService aiService;

    @SuppressWarnings("null")
    @MessageMapping("/chat")
    public void sendMessage(MessageDTO message, Principal principal) {
        UserDetails user = (UserDetails) ((Authentication) principal).getPrincipal();
        Message response = messageService.response(message, user);

        System.out.println("sent the message.");
        messagingTemplate.convertAndSendToUser(user.getUsername(), "/queue/messages", response);
    }

    @GetMapping("/ask")
    public AiResponse ask(@RequestBody String prompt) {
        String result = aiService.askAi(prompt);
        return new AiResponse(result);
    }

    public record AiResponse(String output) {
    }

}
