package com.dashboard.SOFFT.Dashboard.model;

import java.time.LocalDateTime;

import com.dashboard.SOFFT.Dashboard.enums.SenderType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Message {

    private String id;

    private SenderType sender;

    private String username;

    private String content;

    private LocalDateTime date;
}
