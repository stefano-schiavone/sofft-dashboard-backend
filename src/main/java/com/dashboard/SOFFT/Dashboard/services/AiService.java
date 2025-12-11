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
    private final GrpcClientService grpcClientService;


    @Override
    public String askAi(String prompt) {
        try {
            String response = grpcClientService.askAi(prompt);
            return response != null ? response : "AI returned no response.";
        } catch (Exception e) {
            log.error("AI error in askAi: {}", e.getMessage());
            return "Technical AI error: " + e.getMessage();
        }
    }

    @Override
    public String getLastMonthSalesSummary() {
        try {

            // timezones and teremining the previous month depending on in which month we
            // are currently
            java.time.YearMonth now = java.time.YearMonth.now();
            java.time.YearMonth lastMonth = now.minusMonths(1);

            int year = lastMonth.getYear();
            int month = lastMonth.getMonthValue();

            int offers = dashboardRepository.countOffersForMonth(year, month);
            int orders = dashboardRepository.countOrdersForMonth(year, month);
            Double revenue = dashboardRepository.revenueForMonth(year, month);
            String bestSales = dashboardRepository.bestSalesPersonForMonth(year, month);
            String topCountryCode = dashboardRepository.topCountryByOffersForMonth(year, month);

            String topCountry = (topCountryCode != null && !topCountryCode.isBlank())
                    ? new Locale("", topCountryCode).getDisplayCountry(Locale.ENGLISH)
                    : "Unknown";

            String monthName = lastMonth.getMonth().name();
            String niceMonthName = monthName.substring(0, 1).toUpperCase() +
                    monthName.substring(1).toLowerCase();

            String prompt = """
                    You are a sales performance analyst. Write a clear business summary (4–6 sentences)
                    about the sales performance for %s %d using ONLY the data below:

                    KPIs (%s %d):
                    - Sales Offers Created: %d
                    - Sales Orders Converted: %d
                    - Revenue (EUR): %.2f
                    - Best Salesperson: %s
                    - Country with Most Offers: %s

                    Highlight performance, trends, and 1–2 concrete recommendations for improvement.
                    """.formatted(
                    niceMonthName, year,
                    niceMonthName, year,
                    offers,
                    orders,
                    revenue != null ? revenue : 0.0,
                    bestSales != null ? bestSales : "N/A",
                    topCountry);

            return askAi(prompt);

        } catch (Exception e) {
            log.error("AI Last Month Summary Error: {}", e.getMessage());
            return "Could not generate last month summary: " + e.getMessage();
        }
    }

}
