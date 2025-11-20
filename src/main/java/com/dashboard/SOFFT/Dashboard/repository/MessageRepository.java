package com.dashboard.SOFFT.Dashboard.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dashboard.SOFFT.Dashboard.repository.entity.MessageEntity;

public interface MessageRepository extends JpaRepository<MessageEntity, Long> {

}
