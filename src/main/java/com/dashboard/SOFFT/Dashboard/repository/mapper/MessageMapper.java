package com.dashboard.SOFFT.Dashboard.repository.mapper;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.dashboard.SOFFT.Dashboard.model.Message;
import com.dashboard.SOFFT.Dashboard.repository.entity.MessageEntity;

@Component
public class MessageMapper {
    public Message toModel(MessageEntity message) {
        if (message == null) {
            return null;
        }
        return Message.builder().id(message.getId()).sender(message.getSender()).content(message.getContent())
                .date(message.getDate() == null ? LocalDateTime.now() : message.getDate()).build();
    }

    public MessageEntity toEntity(Message message) {
        if (message == null) {
            return null;
        }
        return MessageEntity.builder().id(message.getId()).sender(message.getSender()).content(message.getContent())
                .date(message.getDate() == null ? LocalDateTime.now() : message.getDate()).build();
    }
}
