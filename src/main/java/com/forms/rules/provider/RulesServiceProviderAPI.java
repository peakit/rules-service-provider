package com.forms.rules.provider;

import com.forms.rules.provider.dto.RuleEvaluationRequest;
import com.forms.rules.provider.dto.RuleEvaluationResponse;
import com.forms.rules.provider.dto.ExtractedRuleOperandsResponse;
import com.forms.rules.provider.service.RulesServiceProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

/**
 * Public API for Rules Service Provider
 * This is the main entry point for all calling services
 * 
 * Usage:
 *   @Autowired
 *   private RulesServiceProviderAPI rulesAPI;
 *   
 *   Set<String> forms = rulesAPI.getApplicableForms("NY", "Pre-Bind", "LM", contextData);
 *   
 *   ExtractedRuleOperandsResponse operands = rulesAPI.extractRuleOperands("NY", "Pre-Bind", "LM", "Auto");
 */
@Slf4j
@Component
public class RulesServiceProviderAPI {

    private final RulesServiceProvider rulesServiceProvider;

    public RulesServiceProviderAPI(RulesServiceProvider rulesServiceProvider) {
        this.rulesServiceProvider = rulesServiceProvider;
    }

    /**
     * Get applicable forms for a given context
     * This is the primary method for most use cases
     *
     * @param jurisdiction Geographic region (e.g., "NY", "NJ", "Indiana")
     * @param bindStage Policy lifecycle stage (e.g., "Pre-Bind", "Post-Bind")
     * @param tenant Organization (e.g., "LM", "Safeco")
     * @param contextData Customer/application context for rule evaluation
     * @return Set of applicable form names
     * 
     * Example:
     *   Map<String, Object> context = new HashMap<>();
     *   context.put("age", 28);
     *   context.put("income", 85000);
     *   
     *   Set<String> forms = rulesAPI.getApplicableForms("NY", "Pre-Bind", "LM", context);
     *   // forms = {"DriversLicense", "InsuranceForm", "PremiumForm"}
     */
    public Set<String> getApplicableForms(String jurisdiction, String bindStage, String tenant, String lineOfBusiness, Map<String, Object> contextData) {
        log.debug("RulesServiceProviderAPI.getApplicableForms called with jurisdiction={}, bindStage={}, tenant={}, lineOfBusiness={}",
                jurisdiction, bindStage, tenant, lineOfBusiness);
        return rulesServiceProvider.getApplicableForms(jurisdiction, bindStage, tenant, lineOfBusiness, contextData);
    }

    /**
     * Evaluate rules and get detailed response
     *
     * @param jurisdiction Geographic region
     * @param bindStage Policy lifecycle stage
     * @param tenant Organization
     * @param contextData Customer/application context
     * @return Detailed rule evaluation response including rule matches
     */
    public RuleEvaluationResponse evaluateRulesDetailed(String jurisdiction, String bindStage, String tenant, String lineOfBusiness, Map<String, Object> contextData) {
        log.debug("RulesServiceProviderAPI.evaluateRulesDetailed called with jurisdiction={}, bindStage={}, tenant={}, lineOfBusiness={}",
                jurisdiction, bindStage, tenant, lineOfBusiness);
        return rulesServiceProvider.evaluateRules(jurisdiction, bindStage, tenant, lineOfBusiness, contextData);
    }

    /**
     * Evaluate rules using a request object
     *
     * @param request Rule evaluation request
     * @return Detailed rule evaluation response
     */
    public RuleEvaluationResponse evaluateRulesDetailed(RuleEvaluationRequest request) {
        log.debug("RulesServiceProviderAPI.evaluateRulesDetailed called with request");
        return rulesServiceProvider.evaluateRules(request);
    }

    /**
     * Extract rule operands for a given context
     * Returns the variable names used in rules
     *
     * @param jurisdiction Geographic region
     * @param bindStage Policy lifecycle stage
     * @param tenant Organization
     * @param lineOfBusiness Line of business (optional filter)
     * @return Response containing extracted operands from applicable rules
     * 
     * Example:
     *   ExtractedRuleOperandsResponse response = rulesAPI.extractRuleOperands("NY", "Pre-Bind", "LM", "Auto");
     *   // response.getOperands() = {"age", "income", "location"}
     */
    public ExtractedRuleOperandsResponse extractRuleOperands(String jurisdiction, String bindStage, String tenant, String lineOfBusiness) {
        log.debug("RulesServiceProviderAPI.extractRuleOperands called with jurisdiction={}, bindStage={}, tenant={}, lineOfBusiness={}",
                jurisdiction, bindStage, tenant, lineOfBusiness);
        return rulesServiceProvider.extractRuleOperands(jurisdiction, bindStage, tenant, lineOfBusiness);
    }
}
