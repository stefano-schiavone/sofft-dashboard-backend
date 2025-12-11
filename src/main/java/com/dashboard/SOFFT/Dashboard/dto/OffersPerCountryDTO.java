package com.dashboard.SOFFT.Dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OffersPerCountryDTO {
    private String country;
    private Long offersCount;
}