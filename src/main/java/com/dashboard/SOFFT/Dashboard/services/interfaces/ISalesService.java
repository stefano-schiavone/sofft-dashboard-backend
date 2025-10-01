package com.dashboard.SOFFT.Dashboard.services.interfaces;

import com.dashboard.SOFFT.Dashboard.model.SalesPerson;

public interface ISalesService {
    SalesPerson findTopSalesPerson();
    String findCountryWithMaxSalesOrders();  
}
