package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.dto.CompanyNoAddressDTO;
import com.dashboard.SOFFT.Dashboard.dto.ExpiredOfferDTO;
import com.dashboard.SOFFT.Dashboard.dto.MissingPriceDTO;
import com.dashboard.SOFFT.Dashboard.dto.ProductSalesOfferLineDTO;
import com.dashboard.SOFFT.Dashboard.repository.CrossSellProductRepository;
import com.dashboard.SOFFT.Dashboard.repository.CustomerCompanyRepository;
import com.dashboard.SOFFT.Dashboard.repository.DeliveryRepository;
import com.dashboard.SOFFT.Dashboard.repository.DiscountRepository;
import com.dashboard.SOFFT.Dashboard.repository.PortRepository;
import com.dashboard.SOFFT.Dashboard.repository.ProductRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferLineRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;
import com.dashboard.SOFFT.Dashboard.repository.SellerRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.CrossSellProductEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.CustomerCompanyEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.DeliveryEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.DiscountEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.PortEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.ProductEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferLineEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.SellerEntity;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnomalyService {
    private final SalesOfferRepository salesOfferRepository;
    private final ProductRepository productRepository;
    private final DeliveryRepository deliveryRepository;
    private final SalesOfferLineRepository salesOfferLineRepository;
    private final CustomerCompanyRepository customerCompanyRepository;
    private final CrossSellProductRepository crossSellProductRepository;
    private final SellerRepository sellerRepository;
    private final PortRepository portRepository;
    private final DiscountRepository discountRepository;

    public AnomalyService(SalesOfferRepository salesOfferRepository, ProductRepository productRepository,
            DeliveryRepository deliveryRepository, SalesOfferLineRepository salesOfferLineRepository,
            CustomerCompanyRepository customerCompanyRepository, CrossSellProductRepository crossSellProductRepository,
            SellerRepository sellerRepository, PortRepository portRepository, DiscountRepository discountRepository) {
        this.salesOfferRepository = salesOfferRepository;
        this.productRepository = productRepository;
        this.deliveryRepository = deliveryRepository;
        this.salesOfferLineRepository = salesOfferLineRepository;
        this.customerCompanyRepository = customerCompanyRepository;
        this.crossSellProductRepository = crossSellProductRepository;
        this.sellerRepository = sellerRepository;
        this.portRepository = portRepository;
        this.discountRepository = discountRepository;
    }

    public List<ExpiredOfferDTO> getExpiredActiveOffers() {
        return salesOfferRepository.findExpiredActiveOffers()
                .stream()
                .map(x -> new ExpiredOfferDTO(
                        x.getUuid(),
                        x.getReferenceId(),
                        x.getStatus(),
                        x.getExpiresAt()))
                .toList();
    }

    public List<MissingPriceDTO> getMissingPrices() {
        return salesOfferRepository.findMissingPrices()
                .stream()
                .map(s -> new MissingPriceDTO(
                        s.getUuid(),
                        s.getReferenceId(),
                        s.getTotalPriceExcludingVat() != null ? s.getTotalPriceExcludingVat().getUuid() : null))
                .toList();
    }

    public List<ProductEntity> findProductsWithMissingFields() {
        return productRepository.findProductsWithMissingFields();
    }

    public List<DeliveryEntity> findDeliveriesWithMissingFields() {
        return deliveryRepository.findByFromAddressIsNullOrToAddressIsNullOrShippingIsNull();
    }

    public List<ProductSalesOfferLineDTO> findProductsWithMultipleSalesOfferLines() {
        List<SalesOfferLineEntity> lines = salesOfferLineRepository.findByProductIsNotNullAndSalesOfferStatus(1);

        Map<String, List<SalesOfferLineEntity>> grouped = lines.stream()
                .collect(Collectors.groupingBy(sol -> sol.getProduct().getUuid()));

        List<ProductSalesOfferLineDTO> dtos = new ArrayList<>();

        for (Map.Entry<String, List<SalesOfferLineEntity>> entry : grouped.entrySet()) {
            String productUuid = entry.getKey();
            List<String> salesOfferLineIds = entry.getValue().stream()
                    .map(SalesOfferLineEntity::getUuid)
                    .toList();
            Long count = (long) salesOfferLineIds.size();

            if (count > 1) {
                dtos.add(new ProductSalesOfferLineDTO(productUuid, salesOfferLineIds, count));
            }
        }

        return dtos;
    }

    public List<SalesOfferLineEntity> findLinesWithMissingPrice() {
        return salesOfferLineRepository.findLinesWithMissingPrice();
    }

    public List<CompanyNoAddressDTO> findCompaniesWithoutAddress() {
        List<CustomerCompanyEntity> companies = customerCompanyRepository.findCompaniesWithoutAddress();

        return companies.stream()
                .map(cc -> new CompanyNoAddressDTO(cc.getName(), cc.getUuid()))
                .toList();
    }

    public List<CrossSellProductEntity> findCrossSellProductsMissingPrice() {
        return crossSellProductRepository.findCrossSellProductsMissingPrice();
    }

    public List<SellerEntity> findSellersWithInvalidDepot() {
        return sellerRepository.findSellersWithInvalidDepot();
    }

    public List<ProductEntity> findProductsWithInvalidMileage() {
        return productRepository.findProductsWithInvalidMileage();
    }

    public List<PortEntity> findPortsWithMissingCountryCode() {
        return portRepository.findPortsWithMissingCountryCode();
    }

    public List<DiscountEntity> findDiscountsWithMissingPrice() {
        return discountRepository.findDiscountsWithMissingPrice();
    }
}
