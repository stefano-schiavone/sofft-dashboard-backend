package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.dto.OctoberSalesData;
import com.dashboard.SOFFT.Dashboard.dto.TimelineSummary;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferOrderRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesPersonRepository;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IAiService;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ITimelineService;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AiService implements IAiService {

    private static final Logger logger = LoggerFactory.getLogger(AiService.class);

    private final OpenAiChatModel openAiChatModel;
    private final ITimelineService timelineService;
    private final SalesOfferRepository salesOfferRepository;
    private final SalesOfferOrderRepository salesOfferOrderRepository;
    private final SalesPersonRepository salesPersonRepository;

    @Override
    public String askAi(String prompt) {
        try {
            logger.info("AI Service: Processing custom prompt - {}", prompt);

            String systemMessage = """
                You are a sales data analyst assistant for a vehicle sales dashboard.
                You receive aggregated KPI numbers from the BAS World SOFFT system.
                Always base your answer ONLY on the numeric data provided in the prompt.
                If something is unknown, say that it is not available.
                Keep the answer concise (5-10 sentences) and business-oriented.
                """;

            String fullPrompt = systemMessage + "\n\nUser Question: " + prompt;

            ChatResponse response = openAiChatModel.call(new Prompt(fullPrompt));
            return response.getResult().getOutput().getContent();
        } catch (Exception e) {
            logger.error("AI Service Error in askAi: {}", e.getMessage(), e);
            return "I’m sorry, I could not process your request due to a technical error: "
                    + e.getClass().getSimpleName() + " - " + e.getMessage();
        }
    }

    @Override
    public String getOctoberSalesSummary() {
        try {
            // 1) Load real October data from the DB
            OctoberSalesData data = loadOctoberDataFromDatabase();

            // 2) Build a rich prompt with your REAL numbers
            String analysisPrompt = String.format("""
                You are a sales performance analyst. Use ONLY the data below.

                October Sales Metrics:
                - Total Revenue: €%,.2f
                - Total Offers Created: %d
                - Total Orders Converted: %d
                - Total Offer Lines: %d
                - Best Performing Salesperson (overall): %s
                - Top Revenue Country (overall): %s
                - Top Offers Country (overall): %s

                Please write a short business summary (5-8 sentences) that:
                1. Describes overall performance for October.
                2. Comments on efficiency and conversion (orders vs offers).
                3. Highlights the role of the best salesperson.
                4. Mentions the strongest countries and what that means.
                5. Gives 2–3 actionable suggestions for the sales team.
                """,
                data.getTotalRevenue(),
                data.getTotalOffers(),
                data.getTotalOrders(),
                data.getTotalLines(),
                nullToNA(data.getBestSalesman()),
                nullToNA(data.getTopCountryByRevenue()),
                nullToNA(data.getTopCountryByOffers())
            );

            // 3) Send that to OpenAI and return the AI text
            return askAi(analysisPrompt);
        } catch (Exception e) {
            logger.error("AI Service Error in getOctoberSalesSummary: {}", e.getMessage(), e);
            return "I couldn’t generate the October summary because of a technical error: "
                    + e.getClass().getSimpleName() + " - " + e.getMessage();
        }
    }

    /**
     * Reads October data from the REAL database via TimelineService & repositories.
     */
    private OctoberSalesData loadOctoberDataFromDatabase() {
        // You can make the year dynamic or fixed. This uses the current year:
        int year = LocalDate.now().getYear();

        LocalDateTime startDate = LocalDate.of(year, 10, 1).atStartOfDay();
        LocalDateTime endDate   = LocalDate.of(year, 10, 31).atTime(23, 59, 59);

        // This already uses SalesOfferRepository + SalesOfferOrderRepository + SalesOfferLineRepository
        TimelineSummary timeline = timelineService.getTimelineSummary(startDate, endDate);

        OctoberSalesData dto = new OctoberSalesData();
        dto.setTotalOffers((int) timeline.getTotalOffers());
        dto.setTotalOrders((int) timeline.getTotalOrders());
        dto.setTotalLines((int) timeline.getTotalLines());
        dto.setTotalRevenue(BigDecimal.valueOf(timeline.getTotalRevenue()));

        // Reuse existing KPI queries (these are overall, not October-only, but real DB data)
        String bestSalesmanName = salesPersonRepository.findTopSalesPersonName();
        dto.setBestSalesman(bestSalesmanName);

        String topRevenueCountryCode = salesOfferOrderRepository.findTopCountryWithHighestRevenue();
        dto.setTopCountryByRevenue(convertCountryCode(topRevenueCountryCode));

        String topOffersCountryCode = salesOfferRepository.findTopCountryWithMostOffers();
        dto.setTopCountryByOffers(convertCountryCode(topOffersCountryCode));

        return dto;
    }

    private String convertCountryCode(String code) {
        if (code == null || code.isBlank()) return "Unknown";
        try {
            Locale locale = new Locale("", code);
            String name = locale.getDisplayCountry(Locale.ENGLISH);
            return (name == null || name.isBlank()) ? "Unknown" : name;
        } catch (Exception e) {
            return "Unknown";
        }
    }

    private String nullToNA(String v) {
        return (v == null || v.isBlank()) ? "N/A" : v;
    }
}
