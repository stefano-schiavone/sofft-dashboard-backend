package com.dashboard.SOFFT.Dashboard.dto;

import lombok.Data;

@Data
public class TopSalesman {
    private String name;
    private long offers;
    private long value;

    //constructor
    public TopSalesman(String name, long offers, long value) {
        this.name = name;
        this.offers = offers;
        this.value = value;
    }

    //getters & setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getOffers() {
        return offers;
    }

    public void setOffers(long offers) {
        this.offers = offers;
    }

    public long getValue() {
        return value;
    }

    public void setValue(long value) {
        this.value = value;
    }
}



