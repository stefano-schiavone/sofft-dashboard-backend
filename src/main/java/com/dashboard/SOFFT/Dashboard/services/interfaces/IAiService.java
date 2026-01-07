package com.dashboard.SOFFT.Dashboard.services.interfaces;

import java.util.Map;

public interface IAiService {
    String askAi(String prompt, String topicPrompt);
    Map<String, String> salesAndOffersSummary();
    Map<String, String> customerProfitabilityBehavior();
    Map<String, String> deliveryOptimizationSummary();
}