package com.dashboard.SOFFT.Dashboard.dto;

import java.time.LocalDateTime;

public class ExpiredOfferDTO {
    private String uuid;
    private String referenceId;
    private Integer status;
    private LocalDateTime expiresAt;

    public ExpiredOfferDTO(String uuid, String referenceId, Integer status, LocalDateTime expiresAt) {
        this.uuid = uuid;
        this.referenceId = referenceId;
        this.status = status;
        this.expiresAt = expiresAt;
    }

    public String getUuid() { return uuid; }
    public String getReferenceId() { return referenceId; }
    public Integer getStatus() { return status; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
}
