package com.dashboard.SOFFT.Dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

@Data
public class OffersPerVehicle {
    private String date; //example "2025-05-20"
    private Map<String, Integer> vehicleOffers; // key = product.type, value = offer count

    //constructor
    public OffersPerVehicle(String date, Map<String, Integer> vehicleOffers) {
        this.date = date;
        this.vehicleOffers = vehicleOffers;
    }

    //getters & setters
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Map<String, Integer> getVehicleOffers() {
        return vehicleOffers;
    }

    public void setVehicleOffers(Map<String, Integer> vehicleOffers) {
        this.vehicleOffers = vehicleOffers;
    }
}
