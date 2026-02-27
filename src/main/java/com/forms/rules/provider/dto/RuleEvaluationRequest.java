package com.forms.rules.provider.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO for rules evaluation request
 * Simplified interface that hides complexity of rule-engine-api
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RuleEvaluationRequest {
    private String jurisdiction;      // Required: e.g., NY, NJ, Indiana
    private String bindStage;         // Required: e.g., Pre-Bind, Post-Bind
    private String tenant;            // Required: e.g., LM, Safeco
    private String lineOfBusiness;    // Required: e.g., Auto, Property, etc.
    private Map<String, Object> data; // Required: Customer context for evaluation
}
