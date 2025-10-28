package com.dashboard.SOFFT.Dashboard.dto;

import java.util.List;

public class DashboardData {

    private List<WeeklyData> weekly;
    private Summary summary;
    private List<TopSalesman> topSalesmen;
    private List<TopCountry> topCountries;
    private List<OffersPerVehicle> offersPerVehicle30;

    public DashboardData(List<WeeklyData> weekly,
                         Summary summary,
                         List<TopSalesman> topSalesmen,
                         List<TopCountry> topCountries,
                         List<OffersPerVehicle> offersPerVehicle30) {
        this.weekly = weekly;
        this.summary = summary;
        this.topSalesmen = topSalesmen;
        this.topCountries = topCountries;
        this.offersPerVehicle30 = offersPerVehicle30;
    }

    // getter & setter
    public List<WeeklyData> getWeekly() { return weekly; }
    public void setWeekly(List<WeeklyData> weekly) { this.weekly = weekly; }

    public Summary getSummary() { return summary; }
    public void setSummary(Summary summary) { this.summary = summary; }

    public List<TopSalesman> getTopSalesmen() { return topSalesmen; }
    public void setTopSalesmen(List<TopSalesman> topSalesmen) { this.topSalesmen = topSalesmen; }

    public List<TopCountry> getTopCountries() { return topCountries; }
    public void setTopCountries(List<TopCountry> topCountries) { this.topCountries = topCountries; }

    public List<OffersPerVehicle> getOffersPerVehicle30() { return offersPerVehicle30; }
    public void setOffersPerVehicle30(List<OffersPerVehicle> offersPerVehicle30) { this.offersPerVehicle30 = offersPerVehicle30; }
}
