package com.dashboard.SOFFT.Dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OffersValueOverTimeDTO {
    private String period;     
    private Double totalValue; 
}
