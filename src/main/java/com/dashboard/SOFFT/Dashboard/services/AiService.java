package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.repository.DashboardRepository;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IAiService;

import lombok.RequiredArgsConstructor;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiService implements IAiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);
    private final OpenAiChatModel openAiChatModel;
        private final DashboardRepository dashboardRepository;

    @Override
    public String askAi(String prompt) {
        try {
            String response = openAiChatModel.call(prompt);
            return response != null ? response : "AI returned no response.";
        } catch (Exception e) {
            log.error("AI error in askAi: {}", e.getMessage());
            return "Technical AI error: " + e.getMessage();
        }
    }

    @Override
    public String getOctoberSalesSummary() {
        try {
         
            int offers = dashboardRepository.countOctoberOffers();
            int orders = dashboardRepository.countOctoberOrders();
            Double revenue = dashboardRepository.octoberRevenue();
            String bestSales = dashboardRepository.bestSalesPersonInOctober();
            String topCountryCode = dashboardRepository.topCountryByOffersInOctober();

            String topCountry =
                (topCountryCode != null && !topCountryCode.isBlank())
                    ? new Locale("", topCountryCode).getDisplayCountry(Locale.ENGLISH)
                    : "Unknown";

            
            String prompt = """
                You are a sales performance analyst. Write a clear business summary (4–6 sentences)
                about the October sales performance using ONLY the data below:

                October KPIs:
                - Sales Offers Created: %d
                - Sales Orders Converted: %d
                - Revenue (EUR): %.2f
                - Best Salesperson: %s
                - Country with Most Offers: %s

                Highlight performance, trends, and 1–2 recommendations.
                """.formatted(
                    offers,
                    orders,
                    revenue != null ? revenue : 0.0,
                    bestSales != null ? bestSales : "N/A",
                    topCountry
                );

            
            return askAi(prompt);

        } catch (Exception e) {
            log.error("AI October Summary Error: {}", e.getMessage());
            return "Could not generate October summary: " + e.getMessage();
        }
    }


}
