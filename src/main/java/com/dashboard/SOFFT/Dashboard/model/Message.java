package com.dashboard.SOFFT.Dashboard.model;

import java.time.LocalDateTime;

import com.dashboard.SOFFT.Dashboard.repository.entity.UserEntity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Message {

    private Long id;

    private UserEntity sender;

    private String content;

    private LocalDateTime date;

    private Integer roomId;
}
