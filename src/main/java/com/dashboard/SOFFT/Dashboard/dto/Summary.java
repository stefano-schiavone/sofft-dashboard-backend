package com.dashboard.SOFFT.Dashboard.dto;

import lombok.Data;

@Data
public class Summary {
    private long totalOffers;
    private long totalValue;
    private double leadTime;

    // constructor
    public Summary(long totalOffers, long totalValue, double leadTime) {
        this.totalOffers = totalOffers;
        this.totalValue = totalValue;
        this.leadTime = leadTime;
    }

    //getters & setters
    public long getTotalOffers() {
        return totalOffers;
    }

    public void setTotalOffers(long totalOffers) {
        this.totalOffers = totalOffers;
    }

    public long getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(long totalValue) {
        this.totalValue = totalValue;
    }

    public double getLeadTime() {
        return leadTime;
    }

    public void setLeadTime(double leadTime) {
        this.leadTime = leadTime;
    }
}

