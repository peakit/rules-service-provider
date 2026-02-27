package com.forms.rules.provider.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Rule model used for rule evaluation (mirrors rule-engine-api/rules-decision-service)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rule {
    private Long id;
    private String ruleName;
    private String description;
    private String ruleExpression;
    private String applicableForms;
    private String jurisdiction;
    private String bindStage;
    private String tenant;
    private Boolean active;
    private Long version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
