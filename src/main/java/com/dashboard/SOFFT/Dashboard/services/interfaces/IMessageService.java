package com.dashboard.SOFFT.Dashboard.services.interfaces;

import com.dashboard.SOFFT.Dashboard.model.Message;

public interface IMessageService {

    /* To implement (getting the response first and return it back to client) */
    Message response(Message message);

}