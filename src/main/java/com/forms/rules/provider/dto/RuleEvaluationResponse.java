package com.forms.rules.provider.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

/**
 * DTO for rules evaluation response
 * Simplified response that contains only applicable forms and rule matches
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RuleEvaluationResponse {
    private Set<String> applicableForms;  // Forms applicable to the customer
    private List<RuleMatchResult> ruleMatches; // Individual rule evaluation results
    private String message;               // Summary message
}
