package com.dashboard.SOFFT.Dashboard.dto;

public record CompanyMonthlyOffers(
    String companyName,
    int year,
    int month,
    long offers
) {}