package com.dashboard.SOFFT.Dashboard.dto;

public record OfferTrendDTO(
    String month,
    long sent,
    long accepted
) {}