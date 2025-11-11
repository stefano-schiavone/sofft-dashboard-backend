package com.dashboard.SOFFT.Dashboard.dto;

import java.time.LocalDateTime;

public record OfferRowDto(
        String uuid,
        String referenceId,
        String customerName,
        String salesPersonName,
        Integer status,
        LocalDateTime expiresAt,
        Double totalValue,
        String currency
) {}
