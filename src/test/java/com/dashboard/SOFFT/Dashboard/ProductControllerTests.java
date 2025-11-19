package com.dashboard.SOFFT.Dashboard;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.mockito.Mockito.when;

import com.dashboard.SOFFT.Dashboard.repository.CrossSellProductRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class ProductControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CrossSellProductRepository crossSellProductRepository;

    @Test
    @WithMockUser(username = "username", roles = { "USER" })
    public void getTopFiveProductsRev_shouldReturnListOfTopSalesProducts() throws Exception {
        List<Object[]> mockResult = new ArrayList<>();
        mockResult.add(new Object[] { "Product A", 500.0 });
        mockResult.add(new Object[] { "Product B", 300.0 });

        when(crossSellProductRepository.getTopCrossSalesProductsByRevenue()).thenReturn(mockResult);
        mockMvc.perform(get("/api/products/topfive-csp-revenue")).andDo(print())
                .andExpect(jsonPath("$.size()").value(2)).andExpect(jsonPath("$[0][1]").value("500.0"));
    }

    @Test
    @WithMockUser(username = "username", roles = { "USER" })
    public void getTopFiveProductsSales_shouldReturnListOfTopProductsByQuanity() throws Exception {
        List<Object[]> mockResult = new ArrayList<>();
        mockResult.add(new Object[] { "Product A", 5 });
        mockResult.add(new Object[] { "Product B", 10 });

        when(crossSellProductRepository.getTopCrossSalesProductsByQuantity()).thenReturn(mockResult);
        mockMvc.perform(get("/api/products/topfive-csp-sales")).andDo(print()).andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0][1]").value("5"));
    }

    @Test
    @WithMockUser(username = "username", roles = { "USER" })
    public void getRevenueOverTime_shouldReturnListOfRevenue() throws Exception {
        List<Object[]> mockResult = new ArrayList<>();
        mockResult.add(new Object[] { "2025-11-01", 1000.0 });
        mockResult.add(new Object[] { "2025-11-02", 1200.0 });

        when(crossSellProductRepository.getRevenueOverTime()).thenReturn(mockResult);

        mockMvc.perform(get("/api/products/revenue-csp"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
