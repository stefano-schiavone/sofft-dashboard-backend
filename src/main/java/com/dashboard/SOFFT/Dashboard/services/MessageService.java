package com.dashboard.SOFFT.Dashboard.services;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.dashboard.SOFFT.Dashboard.dto.MessageDTO;
import com.dashboard.SOFFT.Dashboard.enums.SenderType;
import com.dashboard.SOFFT.Dashboard.model.Message;
import com.dashboard.SOFFT.Dashboard.repository.MessageRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.MessageEntity;
import com.dashboard.SOFFT.Dashboard.repository.mapper.MessageMapper;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IAiService;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IMessageService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class MessageService implements IMessageService {
    private final MessageRepository messageRepository;
    private final MessageMapper messageMapper;

    private final IAiService aiService;

    @Override
    public Message response(MessageDTO messageDto, UserDetails userDetails) 
    {
        if (messageDto.getContent() == null) 
        {
            throw new IllegalArgumentException("Content cannot be null.");
        }

        Message message = Message.builder().sender(SenderType.USER).content(messageDto.getContent())
                .username(userDetails.getUsername()).build();

        storeMessage(message);
        String userText = message.getContent().trim().toLowerCase();
        String aiContent;

        if (userText.contains("last month") || userText.contains("summary") || userText.contains("report") ||userText.contains("performance")) 
        {
            aiContent = aiService.getLastMonthSalesSummary();
        } 

        else 
        { 
            aiContent = aiService.askAi(message.getContent());
        }

        //store message in the DB
        MessageEntity aiEntity = storeMessage(
                Message.builder()
                        .content(aiContent)
                        .sender(SenderType.BOT)
                        .username(userDetails.getUsername())
                        .build()
        );

        return messageMapper.toModel(aiEntity);
    }

    @SuppressWarnings("null")
    private MessageEntity storeMessage(Message message) {
        MessageEntity entity = messageMapper.toEntity(message);
        return messageRepository.save(entity);
    }
}
