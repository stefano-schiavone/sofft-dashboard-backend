package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.services.interfaces.IAiService;

import lombok.RequiredArgsConstructor;

import java.util.Map;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiService implements IAiService {

    private final GrpcClientService grpcClientService;
    private final SummariesService summariesService;

    @Override
    public String askAi(String prompt, String topicPrompt) {
        try {
            String response = grpcClientService.askAi(topicPrompt + " " + prompt);
            return response != null ? response : "AI returned no response.";
        } catch (Exception exception) {
            throw new RuntimeException("Issue occured while processing the request: " + exception);
        }
    }

    @Override 
    @Cacheable("customerProfitabilityBehavior")
    public Map<String, String> customerProfitabilityBehavior(){
        return summariesService.customerProfitabilityBehavior();
    }
    
    @Override
    @Cacheable("salesAndOffersSummary")
    public Map<String, String> salesAndOffersSummary() {
        return summariesService.salesAndOffersSummary();
    }
    
    @Override
    @Cacheable("deliveryOptimizationSummary")
    public Map<String, String> deliveryOptimizationSummary() {
        return summariesService.deliveryOptimizationSummary();
    }
}
