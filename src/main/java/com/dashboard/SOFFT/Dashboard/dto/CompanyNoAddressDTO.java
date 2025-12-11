package com.dashboard.SOFFT.Dashboard.dto;

public class CompanyNoAddressDTO {
    public String name;
    public String id;

    public CompanyNoAddressDTO(String name, String id) {
        this.name = name;
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public String getId() {
        return id;
    }
}

