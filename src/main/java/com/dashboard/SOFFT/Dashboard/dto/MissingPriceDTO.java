package com.dashboard.SOFFT.Dashboard.dto;

public class MissingPriceDTO {
    private String uuid;
    private String referenceId;
    private String totalPriceUuid;

    public MissingPriceDTO(String uuid, String referenceId, String totalPriceUuid) {
        this.uuid = uuid;
        this.referenceId = referenceId;
        this.totalPriceUuid = totalPriceUuid;
    }

    public String getUuid() { return uuid; }
    public String getReferenceId() { return referenceId; }
    public String getTotalPriceUuid() { return totalPriceUuid; }
}
