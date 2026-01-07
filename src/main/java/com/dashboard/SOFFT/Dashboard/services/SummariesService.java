package com.dashboard.SOFFT.Dashboard.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.api.common.OpenAiApiClientErrorException;
import org.springframework.stereotype.Service;

import com.dashboard.SOFFT.Dashboard.repository.AddressRepository;
import com.dashboard.SOFFT.Dashboard.repository.CustomerCompanyRepository;
import com.dashboard.SOFFT.Dashboard.repository.ProductRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesPersonRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class SummariesService {
    private final OpenAiChatModel openAiChatModel;

    private final SalesPersonRepository salesPersonRepository;
    private final ProductRepository productRepository;
    private final SalesOfferRepository salesOfferRepository;
    private final CustomerCompanyRepository customerCompanyRepository;
    private final AddressRepository addressRepository;

    private static final String commonPromptPart = """
            Output requirements:
                    -  Plain sentences ONLY
                    - NO quotation marks around names
                    - NO markdown formatting
                    - NO numbered lists (1., 2., 3.)
                    - NO bullet points
                    - NO section headers
                    - Use natural language only
                    - Provide 4 concise insights (max 25 words each)
                    - Include specific numbers
                    - Focus on actionable insights
                    - No technical explanations

            """;

    public Map<String, String> salesAndOffersSummary() {

        String peopleRanking = formatListForAI(salesPersonRepository.salesPersonPerformanceRanking());
        String productTypePerformance = formatListForAI(productRepository.productTypePerformance());
        String offerExirationAnalysis = formatListForAI(salesOfferRepository.offerExpirationAnalysis());
        String revenueBySalesPerson = formatListForAI(salesPersonRepository.revenueBySalesPerson());

        String prompt = String.format("""
                Analyze this sales data and provide key insights:

                SALESPEOPLE: %s
                PRODUCTS: %s
                EXPIRATIONS: %s
                REVENUE: %s

                Analyze sales data for key insights only:

                Data provided.

                Provide:
                1. Why top performer excels (specific differentiator)
                2. Why best product type wins (market insight)
                3. Root cause of expired offers (process gap)
                4. One high-impact action to improve revenue

                %s
                """, peopleRanking, productTypePerformance,
                offerExirationAnalysis, revenueBySalesPerson, commonPromptPart);

        Map<String, String> response = new HashMap<>();
        response.put("summary", generateSummary(prompt));

        return response;
    }

    public Map<String, String> customerProfitabilityBehavior() {

        String customerLifeTimeValue = formatListForAI(customerCompanyRepository.customerLifeTimeValue());
        String topCustomersByRevenue = formatListForAI(customerCompanyRepository.topCustomersByRevenue());
        String geographicRevenueDistribution = formatListForAI(addressRepository.geographicRevenueDistribution());

        String prompt = String.format("""
                Analyze this sales data and provide key insights:

                Customer Life Time Value: %s
                Top Customers By Revenue: %s
                Geographic Revenue Distribution: %s

                Analyze sales data for key insights only:

                Data provided.

                ANALYSIS QUESTIONS:
                1. Which customer segment generates the most value? (patterns in top 3)
                2. What geographic regions show the highest ROI?
                3. Is there correlation between customer tenure and revenue?
                4. One action to increase customer profitability?

                %s
                """,
                customerLifeTimeValue,
                topCustomersByRevenue,
                geographicRevenueDistribution, commonPromptPart);

        Map<String, String> response = new HashMap<>();
        response.put("summary", generateSummary(prompt));

        return response;
    }

    public Map<String, String> deliveryOptimizationSummary() {

        String deliveryPerformance = formatListForAI(addressRepository.deliveryPerformance());
        String portEfficiencyAnalysis = formatListForAI(addressRepository.portEfficiencyAnalysis());
        String routeCostAnalysis = formatListForAI(addressRepository.routeCostAnalysis());

        String prompt = String.format("""
                Analyze this sales data and provide key insights:

                Delivery Performance: %s
                Port Efficiency Analysis: %s
                Route Cost Analysis: %s

                Analyze sales data for key insights only:

                Data provided.

                ANALYSIS QUESTIONS:
                    1. Which shipping routes are most expensive and why? (look for patterns)
                    2. What's the average delivery time vs cost correlation? (speed vs price trade-off)
                    3. Are there any outlier deliveries? (extremely fast/slow or cheap/expensive)
                    4. Which incoterms are most cost-effective?

                %s
                """,
                deliveryPerformance,
                portEfficiencyAnalysis,
                routeCostAnalysis, commonPromptPart);

        Map<String, String> response = new HashMap<>();
        response.put("summary", generateSummary(prompt));

        return response;
    }

    private String generateSummary(String prompt) {
        try {
            String output = openAiChatModel.call(prompt);
            return output != null ? output : "No output.";
        } catch (OpenAiApiClientErrorException exception) {
            throw new RuntimeException("Issue occured while processing the request: " + exception);
        }
    }

    private String formatListForAI(List<Object[]> data) {
        StringBuilder sb = new StringBuilder("[");
        for (Object[] row : data) {
            sb.append("[");
            for (int i = 0; i < row.length; i++) {

                if (row[i] == null) {
                    sb.append("null");
                } else {

                    if (row[i] instanceof Number) {
                        if (row[i] instanceof Double || row[i] instanceof Float) {
                            sb.append(String.format("%.1f", row[i]));
                        } else {
                            sb.append(row[i]);
                        }
                    } else if (row[i] instanceof String) {
                        sb.append("\"").append(row[i]).append("\"");
                    } else {
                        sb.append(row[i]);
                    }
                }
                if (i < row.length - 1)
                    sb.append(", ");
            }
            sb.append("], ");
        }
        if (!data.isEmpty()) {
            sb.setLength(sb.length() - 2);
        }
        sb.append("]");
        return sb.toString();
    }

}
