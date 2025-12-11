package com.dashboard.SOFFT.Dashboard.controllers;

import com.dashboard.SOFFT.Dashboard.dto.CompanyNoAddressDTO;
import com.dashboard.SOFFT.Dashboard.dto.ExpiredOfferDTO;
import com.dashboard.SOFFT.Dashboard.dto.MissingPriceDTO;
import com.dashboard.SOFFT.Dashboard.dto.ProductSalesOfferLineDTO;
import com.dashboard.SOFFT.Dashboard.repository.entity.CrossSellProductEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.CustomerCompanyEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.DeliveryEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.DiscountEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.PortEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.ProductEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferLineEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.SellerEntity;
import com.dashboard.SOFFT.Dashboard.services.AnomalyService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;


@RestController
@RequestMapping("/api/anomalies")
public class AnomalyController {
    private final AnomalyService service;

    public AnomalyController(AnomalyService service) {
        this.service = service;
    }

    @GetMapping("/expired-offers")
    @PreAuthorize("hasRole('USER')")
    public List<ExpiredOfferDTO> expiredOffers() {
        return service.getExpiredActiveOffers();
    }

    @GetMapping("/missing-prices")
    @PreAuthorize("hasRole('USER')")
    public List<MissingPriceDTO> missingPrices() {
        return service.getMissingPrices();
    }

    @GetMapping("/product")
    @PreAuthorize("hasRole('USER')")
    public List<ProductEntity > findProductsWithMissingFields() {
        return service.findProductsWithMissingFields();
    }

    @GetMapping("/delivery")
    @PreAuthorize("hasRole('USER')")
    public List<DeliveryEntity> findDeliveriesWithMissingFields() {
        return service.findDeliveriesWithMissingFields();
    }

    @GetMapping("/sales-offer")
    @PreAuthorize("hasRole('USER')")
    public List<ProductSalesOfferLineDTO> findProductsWithMultipleSalesOfferLines() {
        return service.findProductsWithMultipleSalesOfferLines();
    }

    @GetMapping("/lines-missing-prices")
    @PreAuthorize("hasRole('USER')")
    public List<SalesOfferLineEntity> findLinesWithMissingPrice() {
        return service.findLinesWithMissingPrice();
    }

    @GetMapping("/cc-missing-address")
    @PreAuthorize("hasRole('USER')")
    public List<CompanyNoAddressDTO> findCompaniesWithoutAddress() {
        return service.findCompaniesWithoutAddress();
    }

    @GetMapping("/cross-sales-missing-prices")
    @PreAuthorize("hasRole('USER')")
    public List<CrossSellProductEntity> findCrossSellProductsMissingPrice() {
        return service.findCrossSellProductsMissingPrice();
    }

    @GetMapping("/seller")
    @PreAuthorize("hasRole('USER')")
    public List<SellerEntity> findSellersWithInvalidDepot() {
        return service.findSellersWithInvalidDepot();
    }

    @GetMapping("/productss")
    @PreAuthorize("hasRole('USER')")
    public List<ProductEntity> findProductsWithInvalidMileage() {
        return service.findProductsWithInvalidMileage();
    }

    @GetMapping("/ports")
    @PreAuthorize("hasRole('USER')")
    public List<PortEntity> findPortsWithMissingCountryCode() {
        return service.findPortsWithMissingCountryCode();
    }

    @GetMapping("/discount")
    @PreAuthorize("hasRole('USER')")
    public List<DiscountEntity> findDiscountsWithMissingPrice() {
        return service.findDiscountsWithMissingPrice();
    }

    // A general endpoint collecting all anomaly checks and returns an overview
    @GetMapping("")
    @PreAuthorize("hasRole('USER')")
    public Map<String, Object> overview() {
        Map<String, Object> out = new HashMap<>();
        out.put("expiredOffers", service.getExpiredActiveOffers());
        out.put("missingPrices", service.getMissingPrices());
        out.put("productsWithMissingFields", service.findProductsWithMissingFields());
        out.put("deliveriesWithMissingFields", service.findDeliveriesWithMissingFields());
        out.put("productsWithMultipleSalesOfferLines", service.findProductsWithMultipleSalesOfferLines());
        out.put("linesWithMissingPrice", service.findLinesWithMissingPrice());
        out.put("companiesWithoutAddress", service.findCompaniesWithoutAddress());
        out.put("crossSellProductsMissingPrice", service.findCrossSellProductsMissingPrice());
        out.put("sellersWithInvalidDepot", service.findSellersWithInvalidDepot());
        out.put("productsWithInvalidMileage", service.findProductsWithInvalidMileage());
        out.put("portsWithMissingCountryCode", service.findPortsWithMissingCountryCode());
        out.put("discountsWithMissingPrice", service.findDiscountsWithMissingPrice());
        return out;
    }
}
