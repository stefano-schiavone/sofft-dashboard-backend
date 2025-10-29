package com.dashboard.SOFFT.Dashboard.dto;

public record MonthSentAcceptedDto(
        String month, 
        Long sent,
        Long accepted
){}
