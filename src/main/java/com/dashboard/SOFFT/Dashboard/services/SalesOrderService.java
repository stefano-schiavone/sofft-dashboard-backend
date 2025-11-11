package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.dto.OrdersTableDTO;
import com.dashboard.SOFFT.Dashboard.dto.OrdersStatsDTO;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferOrderRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferOrderEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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

    public OrdersStatsDTO getDashboardStats() {
        
        double revenue = orderRepository.calculateRevenueByStatusAndDateRange(STATUS_DELIVERED, null, null);
        long pending = orderRepository.countByStatus(STATUS_PENDING);
        long shipped = orderRepository.countByStatus(STATUS_SHIPPED);
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        long delivered30d = orderRepository.countByStatusAndStartDate(STATUS_DELIVERED, thirtyDaysAgo);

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

    public List<OrdersTableDTO> getOrdersForTable() {
        return orderRepository.findAll().stream()
            .map(this::mapOrderToDTO) 
            .collect(Collectors.toList());
    }
    
    // Helper method to map Entity to DTO
    private OrdersTableDTO mapOrderToDTO(SalesOfferOrderEntity order) {
        
        // Check if order or linked offer is null
        if (order == null) {
            return new OrdersTableDTO("N/A", "N/A", "Error: Null Order", "N/A", "Unknown", null, 0.0, "EUR");
        }
        
        if (order.getSalesOffer() == null) {
            return new OrdersTableDTO(order.getOrderId(), "ORD-???", "Error: Missing Offer", "N/A", "Unknown", order.getCreatedAt(), 0.0, "EUR");
        }

        // Get linked offer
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
            order.getOrderId(), // Use order ID/UUID
            orderId, 
            customerName,
            salesPersonName,
            mapStatusToString(statusInt), // Pass integer status
            order.getCreatedAt(),
            totalValue,
            currency
        );
    }

    // Helper to map integer status to String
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