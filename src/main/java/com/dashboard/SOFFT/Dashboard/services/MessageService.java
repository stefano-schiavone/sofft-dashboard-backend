package com.dashboard.SOFFT.Dashboard.services;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.dashboard.SOFFT.Dashboard.dto.MessageDTO;
import com.dashboard.SOFFT.Dashboard.enums.SenderType;
import com.dashboard.SOFFT.Dashboard.model.Message;
import com.dashboard.SOFFT.Dashboard.repository.MessageRepository;
import com.dashboard.SOFFT.Dashboard.repository.UserRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.MessageEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.UserEntity;
import com.dashboard.SOFFT.Dashboard.repository.mapper.MessageMapper;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IAiService;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IMessageService;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class MessageService implements IMessageService {
    private final MessageRepository messageRepository;
    private final MessageMapper mapper;
    private final IAiService aiService;
    private final UserRepository userRepository;

    @Override
    public Message response(MessageDTO messageDto, UserDetails userDetails) {
        if (messageDto.getContent() == null) {
            throw new IllegalArgumentException("Content cannot be null.");
        }

        UserEntity user = userRepository
                .findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new EntityNotFoundException(
                        "User with email " + userDetails.getUsername() + " not found"));

        Message message = Message.builder().sender(SenderType.USER).content(messageDto.getContent()).user(user).build();

        storeMessage(message);

        String aiContent = aiService.askAi(message.getContent());

        MessageEntity aiEntity = storeMessage(
                Message.builder().content(aiContent).sender(SenderType.BOT).user(user).build());

        return mapper.toModel(aiEntity);
    }

    @SuppressWarnings("null")
    private MessageEntity storeMessage(Message message) {
        MessageEntity entity = mapper.toEntity(message);
        return messageRepository.save(entity);
    }
}
