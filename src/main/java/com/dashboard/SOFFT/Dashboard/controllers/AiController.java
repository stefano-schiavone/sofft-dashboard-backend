package com.dashboard.SOFFT.Dashboard.controllers;

import lombok.AllArgsConstructor;

import java.security.Principal;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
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
    public void sendMessage(MessageDTO message, Principal principal, SimpMessageHeaderAccessor accessor) {
        UserDetails user = (UserDetails) ((Authentication) principal).getPrincipal();
        String topic = (String) accessor.getSessionAttributes().get("Prompt");
        Message response = messageService.response(message, user, topic);

        System.out.println("sent the message.");
        messagingTemplate.convertAndSendToUser(user.getUsername(), "/queue/messages", response);
    }

    @GetMapping("/sales-offers-summary")
    public ResponseEntity<Map<String, String>> salesOffersSummary() {
        Map<String, String> summary = aiService.salesAndOffersSummary();
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/customer-profitability-summary")
    public ResponseEntity<Map<String, String>> customerProfitabilitySummary() {
        Map<String, String> summary = aiService.customerProfitabilityBehavior();
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/delivery-optimization-summary")
    public ResponseEntity<Map<String, String>> deliveryOptimizationSummary() {
        Map<String, String> summary = aiService.deliveryOptimizationSummary();
        return ResponseEntity.ok(summary);
    }
}
