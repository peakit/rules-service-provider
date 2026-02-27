package com.forms.rules.provider.service;

import com.forms.rules.provider.client.RuleEngineApiClient;
import com.forms.rules.provider.dto.RuleEvaluationRequest;
import com.forms.rules.provider.dto.RuleEvaluationResponse;
import com.forms.rules.provider.dto.ExtractedRuleOperandsResponse;
import com.forms.rules.provider.exception.InvalidRuleRequestException;
import com.forms.rules.provider.exception.RuleEvaluationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.HashSet;

/**
 * Rules Service Provider Implementation
 * Abstracts rule engine API calls for client applications
 * Provides simplified interface to evaluate rules and get applicable forms
 * Communicates only with rule-engine-api, which internally handles rules-decision-service
 */
@Slf4j
@Service
public class RulesServiceProviderImpl implements RulesServiceProvider {

    private final RuleEngineApiClient ruleEngineApiClient;

    public RulesServiceProviderImpl(RuleEngineApiClient ruleEngineApiClient) {
        this.ruleEngineApiClient = ruleEngineApiClient;
    }

    @Override
    public Set<String> getApplicableForms(String jurisdiction, String bindStage, String tenant, String lineOfBusiness, Map<String, Object> contextData) {
        log.debug("Getting applicable forms for jurisdiction={}, bindStage={}, tenant={}, lineOfBusiness={}",
                jurisdiction, bindStage, tenant, lineOfBusiness);

        try {
            RuleEvaluationResponse response = evaluateRules(jurisdiction, bindStage, tenant, lineOfBusiness, contextData);
            return response.getApplicableForms();
        } catch (Exception e) {
            log.error("Error getting applicable forms", e);
            throw new RuleEvaluationException("Error getting applicable forms: " + e.getMessage(), e);
        }
    }

    @Override
    public RuleEvaluationResponse evaluateRules(String jurisdiction, String bindStage, String tenant, String lineOfBusiness, Map<String, Object> contextData) {
        log.debug("Evaluating rules with parameters - jurisdiction={}, bindStage={}, tenant={}, lineOfBusiness={}",
                jurisdiction, bindStage, tenant, lineOfBusiness);

        RuleEvaluationRequest request = RuleEvaluationRequest.builder()
                .jurisdiction(jurisdiction)
                .bindStage(bindStage)
                .tenant(tenant)
                .lineOfBusiness(lineOfBusiness)
                .data(contextData)
                .build();

        return evaluateRules(request);
    }

    @Override
    public RuleEvaluationResponse evaluateRules(RuleEvaluationRequest request) {
        log.debug("Evaluating rules with request - jurisdiction={}, bindStage={}, tenant={}, lineOfBusiness={}",
                request.getJurisdiction(), request.getBindStage(), request.getTenant(), request.getLineOfBusiness());

        validateRequest(request);

        try {
            // Call rule-engine-api which internally handles rules-decision-service
            return ruleEngineApiClient.evaluateRules(request);
        } catch (Exception e) {
            log.error("Error evaluating rules", e);
            throw new RuleEvaluationException("Error evaluating rules: " + e.getMessage(), e);
        }
    }

    @Override
    public ExtractedRuleOperandsResponse extractRuleOperands(String jurisdiction, String bindStage, String tenant, String lineOfBusiness) {
        log.debug("Extracting rule operands for jurisdiction={}, bindStage={}, tenant={}, lineOfBusiness={}",
                jurisdiction, bindStage, tenant, lineOfBusiness);

        try {
            // Call rule-engine-api to get rules with operands
            ExtractedRuleOperandsResponse response = ruleEngineApiClient.extractRuleOperands(
                    jurisdiction, bindStage, tenant, lineOfBusiness);

            log.info("Successfully extracted {} operands from {} rules",
                    response.getOperands().size(), response.getRulesCount());

            return response;
        } catch (Exception e) {
            log.error("Error extracting rule operands", e);
            throw new RuleEvaluationException("Error extracting rule operands: " + e.getMessage(), e);
        }
    }

    /**
     * Validate request parameters
     */
    private void validateRequest(RuleEvaluationRequest request) {
        if (request == null) {
            throw new InvalidRuleRequestException("Request cannot be null");
        }

        if (request.getJurisdiction() == null || request.getJurisdiction().isBlank()) {
            throw new InvalidRuleRequestException("Jurisdiction is required");
        }

        if (request.getBindStage() == null || request.getBindStage().isBlank()) {
            throw new InvalidRuleRequestException("Bind stage is required");
        }

        if (request.getTenant() == null || request.getTenant().isBlank()) {
            throw new InvalidRuleRequestException("Tenant is required");
        }

        if (request.getLineOfBusiness() == null || request.getLineOfBusiness().isBlank()) {
            throw new InvalidRuleRequestException("Line of Business is required");
        }

        if (request.getData() == null || request.getData().isEmpty()) {
            throw new InvalidRuleRequestException("Context data is required");
        }

        log.debug("Request validation passed");
    }
}
