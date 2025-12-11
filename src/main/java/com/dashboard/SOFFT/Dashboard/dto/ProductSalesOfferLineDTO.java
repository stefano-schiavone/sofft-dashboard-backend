package com.dashboard.SOFFT.Dashboard.dto;

import java.util.List;

public class ProductSalesOfferLineDTO {
    private String productUuid;
    private List<String> salesOfferLineIds;
    private Long count;

    public ProductSalesOfferLineDTO(String productUuid, List<String> salesOfferLineIds, Long count) {
        this.productUuid = productUuid;
        this.salesOfferLineIds = salesOfferLineIds;
        this.count = count;
    }

    public String getProductUuid() {
        return productUuid;
    }
    public List<String> getSalesOfferLineIds() {
        return salesOfferLineIds;
    }
    public Long getCount() {
        return count;
    }
}

