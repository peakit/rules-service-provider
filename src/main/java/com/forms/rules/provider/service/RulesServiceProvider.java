package com.forms.rules.provider.service;

import com.forms.rules.provider.dto.RuleEvaluationRequest;
import com.forms.rules.provider.dto.RuleEvaluationResponse;
import com.forms.rules.provider.dto.ExtractedRuleOperandsResponse;

import java.util.Map;
import java.util.Set;

/**
 * Interface for Rules Service Provider
 * Provides simplified interface to evaluate rules and get applicable forms
 */
public interface RulesServiceProvider {

    /**
     * Evaluate rules and get applicable forms
     * This is the main entry point for other services
     *
     * @param jurisdiction Geographic region (e.g., NY, NJ, Indiana)
     * @param bindStage Policy lifecycle stage (e.g., Pre-Bind, Post-Bind)
     * @param tenant Organization (e.g., LM, Safeco)
     * @param lineOfBusiness line of business
     * @param contextData Customer/application context data for rule evaluation
     * @return Applicable forms for the given context
     */
    Set<String> getApplicableForms(String jurisdiction, String bindStage, String tenant, String lineOfBusiness, Map<String, Object> contextData);

    /**
     * Evaluate rules and get detailed response including rule matches
     *
     * @param jurisdiction Geographic region
     * @param bindStage Policy lifecycle stage
     * @param tenant Organization
     * @param contextData Customer/application context data
     * @return Detailed rule evaluation response
     */
    RuleEvaluationResponse evaluateRules(String jurisdiction, String bindStage, String tenant, String lineOfBusiness, Map<String, Object> contextData);

    /**
     * Evaluate rules using RuleEvaluationRequest DTO
     *
     * @param request Rule evaluation request
     * @return Detailed rule evaluation response
     */
    RuleEvaluationResponse evaluateRules(RuleEvaluationRequest request);

    /**
     * Extract rule operands for applicable rules
     * Returns the variable names used in rules for a given context
     *
     * @param jurisdiction Geographic region
     * @param bindStage Policy lifecycle stage
     * @param tenant Organization
     * @param lineOfBusiness Line of business (optional filter)
     * @return Response containing extracted operands from applicable rules
     */
    ExtractedRuleOperandsResponse extractRuleOperands(String jurisdiction, String bindStage, String tenant, String lineOfBusiness);
}
