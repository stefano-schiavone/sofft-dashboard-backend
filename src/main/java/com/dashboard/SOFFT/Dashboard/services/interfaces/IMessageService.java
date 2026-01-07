package com.dashboard.SOFFT.Dashboard.services.interfaces;

import org.springframework.security.core.userdetails.UserDetails;

import com.dashboard.SOFFT.Dashboard.dto.MessageDTO;
import com.dashboard.SOFFT.Dashboard.model.Message;

public interface IMessageService {

    Message response(MessageDTO messageDto, UserDetails userDetails, String prompt);

}