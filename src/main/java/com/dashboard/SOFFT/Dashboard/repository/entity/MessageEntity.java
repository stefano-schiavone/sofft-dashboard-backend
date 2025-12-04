package com.dashboard.SOFFT.Dashboard.repository.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import com.dashboard.SOFFT.Dashboard.enums.SenderType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@Table(name = "message")
@NoArgsConstructor
@AllArgsConstructor
public class MessageEntity {

    @Id
    @Builder.Default
    @Column(name = "uuid", nullable = false)
    private String id = UUID.randomUUID().toString();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SenderType sender;

    @Column(name = "username")
    private String username;

    @Column(name = "content", nullable = false, length = 4000)
    private String content;

    @Column(name = "date", nullable = false)
    private LocalDateTime date;

    @PrePersist
    public void setTime(){
        if (this.date == null){
            this.date = LocalDateTime.now();
        }
    }
}
