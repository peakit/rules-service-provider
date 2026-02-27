package com.forms.rules.provider.controller;

import com.forms.rules.provider.dto.RuleEvaluationRequest;
import com.forms.rules.provider.dto.RuleEvaluationResponse;
import com.forms.rules.provider.dto.ExtractRuleOperandsRequest;
import com.forms.rules.provider.dto.ExtractedRuleOperandsResponse;
import com.forms.rules.provider.service.RulesServiceProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

/**
 * REST Controller for Rules Service Provider
 */
@Slf4j
@RestController
@RequestMapping("/rules")
public class RulesServiceProviderController {

    private final RulesServiceProvider rulesServiceProvider;

    public RulesServiceProviderController(RulesServiceProvider rulesServiceProvider) {
        this.rulesServiceProvider = rulesServiceProvider;
    }

    /**
     * Evaluate rules and return applicable forms
     */
    @PostMapping("/evaluate")
    public ResponseEntity<RuleEvaluationResponse> evaluateRules(@RequestBody RuleEvaluationRequest request) {
        log.info("POST request to evaluate rules for jurisdiction={}, bindStage={}, tenant={}",
                request.getJurisdiction(), request.getBindStage(), request.getTenant());

        try {
            RuleEvaluationResponse response = rulesServiceProvider.evaluateRules(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error evaluating rules", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(RuleEvaluationResponse.builder()
                            .message("Error evaluating rules: " + e.getMessage())
                            .build());
        }
    }

    /**
     * Get applicable forms only
     */
    @PostMapping("/applicable-forms")
    public ResponseEntity<Set<String>> getApplicableForms(@RequestBody RuleEvaluationRequest request) {
        log.info("POST request to get applicable forms for jurisdiction={}, bindStage={}, tenant={}, lineOfBusiness={}",
                request.getJurisdiction(), request.getBindStage(), request.getTenant(), request.getLineOfBusiness());

        try {
            Set<String> forms = rulesServiceProvider.getApplicableForms(
                    request.getJurisdiction(),
                    request.getBindStage(),
                    request.getTenant(),
                    request.getLineOfBusiness(),
                    request.getData()
            );
            return ResponseEntity.ok(forms);
        } catch (Exception e) {
            log.error("Error getting applicable forms", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Set.of());
        }
    }

    /**
     * Extract rule operands from applicable rules
     */
    @PostMapping("/operands/extract")
    public ResponseEntity<ExtractedRuleOperandsResponse> extractRuleOperands(@RequestBody ExtractRuleOperandsRequest request) {
        log.info("POST request to extract rule operands for jurisdiction={}, bindStage={}, tenant={}, lob={}",
                request.getJurisdiction(), request.getBindStage(), request.getTenant(), request.getLineOfBusiness());

        try {
            ExtractedRuleOperandsResponse response = rulesServiceProvider.extractRuleOperands(
                    request.getJurisdiction(),
                    request.getBindStage(),
                    request.getTenant(),
                    request.getLineOfBusiness()
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error extracting rule operands", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ExtractedRuleOperandsResponse.builder()
                            .message("Error extracting rule operands: " + e.getMessage())
                            .build());
        }
    }

    /**
     * Health check
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Rules Service Provider is up and running");
    }
}
