package com.dashboard.SOFFT.Dashboard.services.interfaces;

import java.util.List;
import com.dashboard.SOFFT.Dashboard.dto.*;

public interface IOffersService {
    List<OfferRowDto> listLatest(int limit, int offset);
    OffersKpiDto getKpis();
    List<SalesRepRevenueDto> revenueBySalesRepLast30d();
    List<MonthSentAcceptedDto> sentVsAcceptedLast6Months();
    
} 
