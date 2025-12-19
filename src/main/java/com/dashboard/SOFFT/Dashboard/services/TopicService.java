package com.dashboard.SOFFT.Dashboard.services;

import org.springframework.stereotype.Service;

import com.dashboard.SOFFT.Dashboard.services.interfaces.ITopicService;

@Service
public class TopicService implements ITopicService {
    private static final String salesAndOffersSummaryPrompt = """
            TABLES TO USE: sales_offer, sales_offer_line, product, sales_person, price_breakdown, sales_offer_orders, discount, price


            FOCUS AREAS:
            1. Offer-to-order conversion rates
            2. Salesperson performance rankings
            3. Product type performance analysis
            4. Offer expiration patterns
            5. Revenue by salesperson and product
            """;

    private static final String customerProfitabilityBehavior = """
            TABLES TO USE: customer_company, sales_offer, price_breakdown, person, address

            FOCUS AREAS:
            1. Customer lifetime value calculation
            2. Geographic revenue distribution
            3. Customer contact-to-sales correlation
            4. Company profitability rankings
            5. Regional performance analysis
            """;

    private static final String deliveryOptimizationSummary = """
            TABLES TO USE: delivery, shipping, port, address

            FOCUS AREAS:
            1. Delivery cost and time optimization
            2. Port efficiency analysis
            3. Shipping route performance
            4. Geographic delivery patterns
            5. Incoterm cost-effectiveness
            """;

    @Override
    public String getTopic(String topic) {
        switch (topic) {
            case "Sales And Offers Summary":
                return salesAndOffersSummaryPrompt;
            case "Customer Profitability Behavior":
                return customerProfitabilityBehavior;
            case "Delivery Optimization Summary":
                return deliveryOptimizationSummary;
            default:
                throw new IllegalArgumentException();
        }
    }
}
