package com.forms.rules.provider.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request to extract rule operands from applicable rules
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExtractRuleOperandsRequest {
    
    /**
     * Geographic region (e.g., NY, NJ, Indiana)
     */
    private String jurisdiction;
    
    /**
     * Policy lifecycle stage (e.g., Pre-Bind, Post-Bind)
     */
    private String bindStage;
    
    /**
     * Organization (e.g., LM, Safeco)
     */
    private String tenant;
    
    /**
     * Line of business (optional filter)
     */
    private String lineOfBusiness;
}
