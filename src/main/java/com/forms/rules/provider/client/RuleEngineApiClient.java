package com.forms.rules.provider.client;

import com.forms.rules.provider.dto.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.forms.rules.provider.dto.RuleEvaluationRequest;
import com.forms.rules.provider.dto.RuleEvaluationResponse;
import com.forms.rules.provider.dto.ExtractedRuleOperandsResponse;
import com.forms.rules.provider.exception.RuleEngineApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * HTTP Client for Rule Engine API
 * Handles communication with rule-engine-api service
 * Delegates all evaluation logic to rule-engine-api which internally handles rules-decision-service
 */
@Slf4j
@Component
public class RuleEngineApiClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${rule-engine-api.url:http://localhost:8088}")
    private String ruleEngineApiUrl;

    public RuleEngineApiClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Evaluate rules through rule-engine-api
     * rule-engine-api internally handles rules-decision-service for actual evaluation
     *
     * @param request Rule evaluation request with jurisdiction, bindStage, tenant, and context data
     * @return RuleEvaluationResponse with applicable forms and rule matches
     * @throws RuleEngineApiException if call to rule-engine-api fails
     */
    public RuleEvaluationResponse evaluateRules(RuleEvaluationRequest request) {
        log.info("Calling rule-engine-api to evaluate rules for jurisdiction={}, bindStage={}, tenant={}, lineOfBusiness={}",
                request.getJurisdiction(), request.getBindStage(), request.getTenant(), request.getLineOfBusiness());

        try {
            String url = ruleEngineApiUrl + "/rules/evaluate";
            log.debug("Calling URL: {}", url);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<RuleEvaluationRequest> httpEntity = new HttpEntity<>(request, headers);

            ResponseEntity<ApiResponse> responseEntity = restTemplate.postForEntity(
                    url,
                    httpEntity,
                    ApiResponse.class
            );

            ApiResponse response = responseEntity.getBody();

            if (response == null) {
                log.error("Null response from rule-engine-api");
                throw new RuleEngineApiException("Null response from rule-engine-api");
            }

            if (response.getSuccess() == null || !response.getSuccess()) {
                log.error("rule-engine-api returned error: {}", response.getMessage());
                throw new RuleEngineApiException("rule-engine-api error: " + response.getMessage());
            }

            Object data = response.getData();
            if (data == null) {
                throw new RuleEngineApiException("No evaluation response data from rule-engine-api");
            }

            // Convert data to RuleEvaluationResponse
            RuleEvaluationResponse evaluationResponse = objectMapper.convertValue(data, RuleEvaluationResponse.class);

            log.info("Successfully evaluated rules from rule-engine-api");
            return evaluationResponse;

        } catch (RestClientException e) {
            log.error("Failed to call rule-engine-api: {}", e.getMessage(), e);
            throw new RuleEngineApiException("Failed to call rule-engine-api: " + e.getMessage(), e);
        }
    }

    /**
     * Extract rule operands through rule-engine-api
     * Gets the variable names used in rules for a given context
     *
     * @param jurisdiction Geographic region
     * @param bindStage Policy lifecycle stage
     * @param tenant Organization
     * @param lineOfBusiness Line of business (optional filter)
     * @return Response containing extracted operands from applicable rules
     * @throws RuleEngineApiException if call to rule-engine-api fails
     */
    public ExtractedRuleOperandsResponse extractRuleOperands(String jurisdiction, String bindStage, String tenant, String lineOfBusiness) {
        log.info("Calling rule-engine-api to extract rule operands for jurisdiction={}, bindStage={}, tenant={}",
                jurisdiction, bindStage, tenant);

        try {
            String url = ruleEngineApiUrl + "/rules/operands";
            log.debug("Calling URL: {}", url);

            // Build query parameters
            Map<String, String> params = new HashMap<>();
            params.put("jurisdiction", jurisdiction);
            params.put("bindStage", bindStage);
            params.put("tenant", tenant);
            params.put("lineOfBusiness", lineOfBusiness);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, String>> httpEntity = new HttpEntity<>(params, headers);

            ResponseEntity<ApiResponse> responseEntity = restTemplate.postForEntity(
                    url,
                    httpEntity,
                    ApiResponse.class
            );

            ApiResponse response = responseEntity.getBody();

            if (response == null) {
                log.error("Null response from rule-engine-api");
                throw new RuleEngineApiException("Null response from rule-engine-api");
            }

            if (response.getSuccess() == null || !response.getSuccess()) {
                log.error("rule-engine-api returned error: {}", response.getMessage());
                throw new RuleEngineApiException("rule-engine-api error: " + response.getMessage());
            }

            Object data = response.getData();
            if (data == null) {
                throw new RuleEngineApiException("No operands data from rule-engine-api");
            }

            // Convert data to ExtractedRuleOperandsResponse
            ExtractedRuleOperandsResponse operandsResponse = objectMapper.convertValue(data, ExtractedRuleOperandsResponse.class);

            log.info("Successfully extracted operands from rule-engine-api");
            return operandsResponse;

        } catch (RestClientException e) {
            log.error("Failed to call rule-engine-api: {}", e.getMessage(), e);
            throw new RuleEngineApiException("Failed to call rule-engine-api: " + e.getMessage(), e);
        }
    }

    /**
     * Get the configured rule-engine-api URL
     */
    public String getRuleEngineApiUrl() {
        return ruleEngineApiUrl;
    }
}
