package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.services.interfaces.IAiService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.openai.OpenAiChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiService implements IAiService 
{
    private final OpenAiChatClient chatClient;

    @Override
    public String askAi(String prompt) 
    {
        return chatClient.call(prompt);
    }
}
