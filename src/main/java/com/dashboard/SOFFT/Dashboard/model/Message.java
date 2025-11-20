package com.dashboard.SOFFT.Dashboard.model;

import java.time.LocalDateTime;

import com.dashboard.SOFFT.Dashboard.enums.SenderType;
import com.dashboard.SOFFT.Dashboard.repository.entity.UserEntity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Message {

    private String id;

    private SenderType sender;

    private UserEntity user;

    private String content;

    private LocalDateTime date;
}
