package com.dashboard.SOFFT.Dashboard;

import com.dashboard.SOFFT.Dashboard.dto.OrdersPageDTO;
import com.dashboard.SOFFT.Dashboard.dto.OrdersStatsDTO;
import com.dashboard.SOFFT.Dashboard.dto.OrdersTableDTO;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferOrderRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.*;
import com.dashboard.SOFFT.Dashboard.services.SalesOrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SalesOrderServiceTest {

    @Mock
    private SalesOfferOrderRepository orderRepository;

    @InjectMocks
    private SalesOrderService salesOrderService;

    private SalesOfferOrderEntity mockOrder;
    private SalesOfferEntity mockOffer;

    @BeforeEach
    void setUp() {
        PriceEntity price = new PriceEntity();
        price.setAmount(5000.0);
        price.setCurrency("EUR");

        CustomerCompanyEntity customer = new CustomerCompanyEntity();
        customer.setName("Acme Corp");

        SalesPersonEntity salesPerson = new SalesPersonEntity();
        salesPerson.setName("Kate Russell");

        mockOffer = new SalesOfferEntity();
        mockOffer.setReferenceId("OFF-101");
        mockOffer.setStatus(3); 
        mockOffer.setTotalPriceExcludingVat(price);
        mockOffer.setCustomerCompany(customer);
        mockOffer.setSalesPerson(salesPerson);
        mockOffer.setCurrency("EUR");

        mockOrder = new SalesOfferOrderEntity();
        mockOrder.setOrderId("ORD-2025-001");
        mockOrder.setCreatedAt(LocalDateTime.now());
        mockOrder.setSalesOffer(mockOffer);
    }

    @Test
    void testGetDashboardStats_CalculatesCorrectly() {
        
        when(orderRepository.calculateRevenueByStatusAndDateRange(eq(3), any(), any()))
            .thenReturn(15000.0);
        
        when(orderRepository.countByStatusAndStartDate(eq(1), any()))
            .thenReturn(5L);
        when(orderRepository.countByStatusAndStartDate(eq(2), any()))
            .thenReturn(2L);
        when(orderRepository.countByStatusAndStartDate(eq(3), any()))
            .thenReturn(10L);

        OrdersStatsDTO stats = salesOrderService.getDashboardStats();

        assertNotNull(stats);
        assertTrue(stats.totalRevenue().contains("15.000")); 
        assertEquals(5L, stats.pendingOrders());
        assertEquals(2L, stats.shippedOrders());
        assertEquals(10L, stats.deliveredOrders30d());
    }

    @Test
    void testGetOrdersForTable_UsesOptimizedQuery() {
        String orderId = "ORD-2025-001";
        
        when(orderRepository.findTop50RecentOrderIds()).thenReturn(List.of(orderId));
        when(orderRepository.findAllWithDetailsByOrderIds(List.of(orderId))).thenReturn(List.of(mockOrder));

        List<OrdersTableDTO> result = salesOrderService.getOrdersForTable();

        assertEquals(1, result.size());
        OrdersTableDTO dto = result.get(0);
        
        assertEquals("OFF-101", dto.orderId()); 
        
        assertEquals("Acme Corp", dto.customerName());
        assertEquals("Delivered", dto.status());
    }

    @Test
    void testGetOrdersPageData_ReturnsCombinedDTO() {
        when(orderRepository.findTop50RecentOrderIds()).thenReturn(Collections.emptyList());
        // lenient is used to avoid stubbing issues if logic changes
        lenient().when(orderRepository.calculateRevenueByStatusAndDateRange(anyInt(), any(), any()))
            .thenReturn(0.0);

        OrdersPageDTO pageData = salesOrderService.getOrdersPageData();

        assertNotNull(pageData);
        assertNotNull(pageData.stats());
        assertTrue(pageData.tableData().isEmpty());
    }
}