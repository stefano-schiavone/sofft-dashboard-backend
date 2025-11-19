package com.dashboard.SOFFT.Dashboard.repository.mapper;

import org.springframework.stereotype.Component;

import com.dashboard.SOFFT.Dashboard.model.Message;
import com.dashboard.SOFFT.Dashboard.repository.entity.MessageEntity;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class MessageMapper {

    @Transactional
    public Message toModel(MessageEntity message) {
        if (message == null) {
            return null;
        }
        return Message.builder().id(message.getId()).sender(message.getSender()).username(message.getUsername())
                .content(message.getContent())
                .date(message.getDate())
                .build();
    }

    @Transactional
    public MessageEntity toEntity(Message message) {
        if (message == null) {
            return null;
        }
        return MessageEntity.builder().sender(message.getSender()).username(message.getUsername())
                .content(message.getContent())
                .date(message.getDate())
                .build();
    }
}
