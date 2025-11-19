package com.dashboard.SOFFT.Dashboard.services;

import org.springframework.stereotype.Service;

import com.dashboard.SOFFT.Dashboard.model.Message;
import com.dashboard.SOFFT.Dashboard.repository.MessageRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.MessageEntity;
import com.dashboard.SOFFT.Dashboard.repository.mapper.MessageMapper;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IMessageService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class MessageService implements IMessageService {
    private final MessageRepository messageRepository;
    private final MessageMapper mapper;

    /* To implement (getting the response first and return it back to client) */
    @Override
    public Message response(Message message){
        return null;
    }

    @SuppressWarnings("null")
    public void storeMessage(Message message){
        MessageEntity messageEntity = mapper.toEntity(message);
        messageRepository.save(messageEntity);
    }
}
