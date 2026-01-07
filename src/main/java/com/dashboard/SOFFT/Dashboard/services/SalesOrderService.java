package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.dto.OrdersPageDTO;  
import com.dashboard.SOFFT.Dashboard.dto.OrdersTableDTO;
import com.dashboard.SOFFT.Dashboard.dto.OrdersStatsDTO;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferOrderRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferOrderEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; 


import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.text.NumberFormat;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SalesOrderService {

    private final SalesOfferOrderRepository orderRepository; 

    private static final int STATUS_DELIVERED = 3;
    private static final int STATUS_PENDING = 1;
    private static final int STATUS_SHIPPED = 2;
    private static final int STATUS_CANCELLED = 4; 

    @Transactional(readOnly = true)
    public OrdersPageDTO getOrdersPageData() {
        // call existing stats method
        OrdersStatsDTO stats = getDashboardStats();

        // call existing table data method
        List<OrdersTableDTO> tableData = getOrdersForTable();

        // return combined DTO
        return new OrdersPageDTO(stats, tableData);
    }

    public OrdersStatsDTO getDashboardStats() {
        
        // set time limit
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        LocalDateTime now = LocalDateTime.now();

        // set time limits for all queries
        // revenue (Delivered - 30d)
        double revenue = orderRepository.calculateRevenueByStatusAndDateRange(STATUS_DELIVERED, thirtyDaysAgo, now);
        
        // pending orders
        long pending = orderRepository.countByStatusAllTime(STATUS_PENDING);
        
        // shipped orders
        long shipped = orderRepository.countByStatusAllTime(STATUS_SHIPPED);
        
        // delivered 30d
        long delivered30d = orderRepository.countByStatusSinceStartDate(STATUS_DELIVERED, thirtyDaysAgo);

        NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(Locale.GERMANY);
        currencyFormatter.setMaximumFractionDigits(0);
        String formattedRevenue = currencyFormatter.format(revenue);

        return new OrdersStatsDTO(
            formattedRevenue,
            pending,
            shipped,
            delivered30d
        );
    }

    @Transactional(readOnly = true) 
    public List<OrdersTableDTO> getOrdersForTable() {
       
        List<String> top50Ids = orderRepository.findTop50RecentOrderIds();
        
        // if no data, return empty list
        if (top50Ids.isEmpty()) {
            return List.of();
        }
        
        // take all details for 50 IDs
        List<SalesOfferOrderEntity> orders = orderRepository.findAllWithDetailsByOrderIds(top50Ids);

        // map to DTO
        return orders.stream()
            .map(this::mapOrderToDTO)
            .collect(Collectors.toList());
    }
    
    private OrdersTableDTO mapOrderToDTO(SalesOfferOrderEntity order) {
        
        if (order == null || order.getSalesOffer() == null) {
            return new OrdersTableDTO(order != null ? order.getOrderId() : "N/A", "ORD-???", "Error: Missing Offer Data", "N/A", "Unknown", null, 0.0, "EUR");
        }

        // get linked offer
        var offer = order.getSalesOffer();
   
        String customerName = "N/A";
        if (offer.getCustomerCompany() != null) {
            customerName = offer.getCustomerCompany().getName(); 
        }

        String salesPersonName = "N/A";
        if (offer.getSalesPerson() != null) {
            salesPersonName = offer.getSalesPerson().getName(); 
        }

        double totalValue = 0.0;
        if (offer.getTotalPriceExcludingVat() != null) {
            totalValue = offer.getTotalPriceExcludingVat().getAmount();
        }

        String currency = "EUR";
        if (offer.getCurrency() != null) {
            currency = offer.getCurrency();
        }

        String orderId = "ORD-???";
        if (offer.getReferenceId() != null) {
            orderId = offer.getReferenceId();
        }
        
        Integer statusInt = null;
        if (offer.getStatus() != null) {
            statusInt = offer.getStatus(); 
        }
        
        return new OrdersTableDTO(
            order.getOrderId(), // use order ID/UUID
            orderId, 
            customerName,
            salesPersonName,
            mapStatusToString(statusInt), // pass integer status
            order.getCreatedAt(),
            totalValue,
            currency
        );
    }

    // helper to map integer status to String
    private String mapStatusToString(Integer statusInt) {
        if (statusInt == null) return "Unknown";
        switch (statusInt) {
            case STATUS_PENDING: return "Pending";
            case STATUS_SHIPPED: return "Shipped";
            case STATUS_DELIVERED: return "Delivered";
            case STATUS_CANCELLED: return "Cancelled";
            default: return "Unknown";
        }
    }
}