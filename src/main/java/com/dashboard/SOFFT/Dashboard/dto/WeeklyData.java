package com.dashboard.SOFFT.Dashboard.dto;

import lombok.Data;

@Data
public class WeeklyData {
    private String week;
    private long offers;
    private long value;

    //constructor
    public WeeklyData(String week, long offers, long value) {
        this.week = week;
        this.offers = offers;
        this.value = value;
    }

    // getters & setters
    public String getWeek() {
        return week;
    }

    public void setWeek(String week) {
        this.week = week;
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

