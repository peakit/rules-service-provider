# Rules Service Provider

Rules Service Provider is a **client library** that simplifies rule engine interactions for all microservices in the ecosystem. It abstracts the complexity of calling rule-engine-api and provides a clean, simple interface for evaluating rules and getting applicable forms.

## Overview

### Purpose
Acts as a facade/wrapper around rule-engine-api to provide:
- ✅ Simplified API for rule evaluation
- ✅ Unified request/response handling
- ✅ Automatic validation
- ✅ Error handling and logging
- ✅ Configuration management

### Architecture

```
┌─────────────────────────────────┐
│   Calling Service               │
│  (e.g., orchestrator-service) │
└─────────────────────────────────┘
              ↓
┌─────────────────────────────────┐
│  Rules Service Provider (Lib)   │
│  - Validates requests           │
│  - Handles errors               │
│  - Simplifies API               │
└─────────────────────────────────┘
              ↓
┌─────────────────────────────────┐
│    Rule Engine API (8088)       │
│  - CRUD operations              │
│  - Multi-tenant filtering       │
└─────────────────────────────────┘
```

## Features

- **Simplified API**: Single method call to get applicable forms
- **Request Validation**: Automatic validation of jurisdiction, bindStage, tenant, and data
- **Error Handling**: Custom exceptions for different error scenarios
- **Logging**: Comprehensive logging for debugging
- **Configuration**: Easy configuration via properties
- **Spring Auto-Configuration**: Auto-configured beans for seamless integration

## Installation

### Add to Calling Service pom.xml

```xml
<dependency>
    <groupId>com.forms</groupId>
    <artifactId>rules-service-provider</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Or Build and Use Locally

```bash
cd rules-service-provider
mvn clean install
```

## Configuration

### In application.yml (of calling service)

```yaml
rule-engine-api:
  url: http://localhost:8088  # Default: http://localhost:8088
```

### Or in application.properties

```properties
rule-engine-api.url=http://localhost:8088
```

## Usage

### Basic Usage - Get Applicable Forms (Recommended)

The simplest way to get applicable forms:

```java
import com.forms.rules.provider.RulesServiceProviderAPI;
import org.springframework.beans.factory.annotation.Autowired;

@Component
public class MyService {
    
    @Autowired
    private RulesServiceProviderAPI rulesAPI;
    
    public void processCustomer(String jurisdiction, String bindStage, String tenant) {
        // Prepare context data
        Map<String, Object> context = new HashMap<>();
        context.put("age", 28);
        context.put("income", 85000);
        context.put("vehicleType", "car");
        context.put("maritalStatus", "married");
        
        // Get applicable forms
        Set<String> applicableForms = rulesAPI.getApplicableForms(
            jurisdiction,  // "NY"
            bindStage,     // "Pre-Bind"
            tenant,        // "LM"
            context
        );
        
        // Use applicable forms
        applicableForms.forEach(form -> System.out.println("Applicable form: " + form));
        // Output:
        // Applicable form: DriversLicense
        // Applicable form: InsuranceForm
        // Applicable form: PremiumForm
    }
}
```

### Advanced Usage - Get Detailed Response

For more detailed information including rule matches:

```java
import com.forms.rules.provider.dto.RuleEvaluationResponse;

RuleEvaluationResponse response = rulesAPI.evaluateRulesDetailed(
    jurisdiction,
    bindStage,
    tenant,
    contextData
);

Set<String> forms = response.getApplicableForms();
List<RuleMatchResult> matches = response.getRuleMatches();

matches.forEach(match -> {
    System.out.println("Rule: " + match.getRuleName() + 
                      ", Matched: " + match.getMatched());
});
```

### Using Request Object

For passing complex configurations:

```java
import com.forms.rules.provider.dto.RuleEvaluationRequest;

RuleEvaluationRequest request = RuleEvaluationRequest.builder()
    .jurisdiction("NY")
    .bindStage("Pre-Bind")
    .tenant("LM")
    .data(contextData)
    .build();

RuleEvaluationResponse response = rulesAPI.evaluateRulesDetailed(request);
```

## API Reference

### RulesServiceProviderAPI (Main Interface)

#### getApplicableForms()
```java
Set<String> getApplicableForms(
    String jurisdiction,           // Geographic region
    String bindStage,             // Policy lifecycle stage
    String tenant,                // Organization
    Map<String, Object> contextData // Customer context
)
```
**Returns**: Set of applicable form names

**Throws**: 
- `InvalidRuleRequestException` - If parameters are invalid
- `RuleEvaluationException` - If evaluation fails

**Example**:
```java
Set<String> forms = rulesAPI.getApplicableForms(
    "NY", "Pre-Bind", "LM", context
);
```

#### evaluateRulesDetailed()
```java
RuleEvaluationResponse evaluateRulesDetailed(
    String jurisdiction,
    String bindStage,
    String tenant,
    Map<String, Object> contextData
)
```
**Returns**: Detailed response with forms and rule matches

#### evaluateRulesDetailed()
```java
RuleEvaluationResponse evaluateRulesDetailed(RuleEvaluationRequest request)
```
**Returns**: Detailed response with forms and rule matches

## Data Models

### RuleEvaluationRequest
```java
{
    "jurisdiction": "NY",              // Required
    "bindStage": "Pre-Bind",          // Required
    "tenant": "LM",                    // Required
    "data": {                          // Required, non-empty
        "age": 28,
        "income": 85000,
        "vehicleType": "car"
    }
}
```

### RuleEvaluationResponse
```java
{
    "applicableForms": ["Form1", "Form2"],
    "ruleMatches": [
        {
            "ruleName": "age_rule",
            "matched": true,
            "applicableForms": "Form1,Form2"
        }
    ],
    "message": "Evaluated 2 rules, 2 matched, 2 applicable forms"
}
```

## Exception Handling

### InvalidRuleRequestException
Thrown when request parameters are invalid:
```java
try {
    rulesAPI.getApplicableForms(null, "Pre-Bind", "LM", context);
} catch (InvalidRuleRequestException e) {
    // Handle invalid jurisdiction
    log.error("Invalid request: {}", e.getMessage());
}
```

### RuleEngineApiException
Thrown when rule-engine-api is unreachable or returns error:
```java
try {
    rulesAPI.getApplicableForms("NY", "Pre-Bind", "LM", context);
} catch (RuleEngineApiException e) {
    // Handle API error
    log.error("Rule engine API error: {}", e.getMessage());
}
```

### RuleEvaluationException
Thrown when rule evaluation fails:
```java
try {
    rulesAPI.getApplicableForms("NY", "Pre-Bind", "LM", context);
} catch (RuleEvaluationException e) {
    // Handle evaluation error
    log.error("Rule evaluation failed: {}", e.getMessage());
}
```

## Integration Examples

### Field Acquirer Service

**Before** (Direct rule-engine-api call):
```java
// Old approach - calling rule-engine-api directly
RestTemplate restTemplate = new RestTemplate();
String url = "http://localhost:8088/rules/evaluate";

RuleEvaluationRequest request = RuleEvaluationRequest.builder()
    .jurisdiction("NY")
    .bindStage("Pre-Bind")
    .tenant("LM")
    .data(contextData)
    .build();

ApiResponse<?> response = restTemplate.postForObject(url, request, ApiResponse.class);
// Parse response manually...
```

**After** (Using Rules Service Provider):
```java
// New approach - using Rules Service Provider
@Autowired
private RulesServiceProviderAPI rulesAPI;

Set<String> forms = rulesAPI.getApplicableForms(
    jurisdiction, bindStage, tenant, contextData
);
```

### Customer Resolver Service

```java
@Service
public class CustomerResolverService {
    
    @Autowired
    private RulesServiceProviderAPI rulesAPI;
    
    public void resolveCustomerForms(Customer customer, String jurisdiction) {
        Map<String, Object> context = buildCustomerContext(customer);
        
        Set<String> applicableForms = rulesAPI.getApplicableForms(
            jurisdiction,
            "Pre-Bind",  // or get from policy
            "LM",        // or get from tenant context
            context
        );
        
        // Process applicable forms
        persistApplicableForms(customer, applicableForms);
    }
    
    private Map<String, Object> buildCustomerContext(Customer customer) {
        Map<String, Object> context = new HashMap<>();
        context.put("age", customer.getAge());
        context.put("income", customer.getIncome());
        context.put("maritalStatus", customer.getMaritalStatus());
        return context;
    }
}
```

## Error Handling Best Practices

### Approach 1: Handle Specific Exceptions
```java
try {
    Set<String> forms = rulesAPI.getApplicableForms(
        jurisdiction, bindStage, tenant, context
    );
    // Use forms
} catch (InvalidRuleRequestException e) {
    log.error("Invalid request parameters: {}", e.getMessage());
    // Return user-friendly error
} catch (RuleEngineApiException e) {
    log.error("Rule engine service unavailable: {}", e.getMessage());
    // Return service unavailable error
} catch (RuleEvaluationException e) {
    log.error("Rule evaluation failed: {}", e.getMessage());
    // Return generic error
}
```

### Approach 2: Handle All Exceptions
```java
try {
    Set<String> forms = rulesAPI.getApplicableForms(
        jurisdiction, bindStage, tenant, context
    );
} catch (RuntimeException e) {
    log.error("Error evaluating rules: {}", e.getMessage(), e);
    // Return empty set or default forms
    return new HashSet<>();
}
```

### Approach 3: With Fallback
```java
Set<String> forms;
try {
    forms = rulesAPI.getApplicableForms(
        jurisdiction, bindStage, tenant, context
    );
} catch (Exception e) {
    log.warn("Using fallback forms due to: {}", e.getMessage());
    forms = getFallbackForms(jurisdiction, tenant);
}
```

## Logging

The library provides comprehensive logging at DEBUG level:

```
DEBUG - Request validation passed
DEBUG - Calling rule-engine-api to evaluate rules for jurisdiction=NY, bindStage=Pre-Bind, tenant=LM
DEBUG - Calling URL: http://localhost:8088/rules/evaluate
INFO  - Successfully evaluated rules, found 3 applicable forms
```

Enable debug logging:
```yaml
logging:
  level:
    com.forms.rules.provider: DEBUG
```

## Performance Considerations

1. **Caching**: Implement caching at the calling service level if rules don't change frequently
2. **Async Processing**: Use `@Async` for non-blocking rule evaluation
3. **Batch Evaluation**: Group multiple evaluations if possible
4. **Connection Pooling**: Configure RestTemplate with connection pooling

## Troubleshooting

### Issue: Connection refused to localhost:8088
**Solution**: 
- Verify rule-engine-api is running on port 8088
- Check `rule-engine-api.url` configuration
- Verify network connectivity

### Issue: Invalid request errors
**Solution**:
- Ensure jurisdiction, bindStage, tenant are not null/empty
- Verify context data is not empty
- Check parameter spelling and case sensitivity

### Issue: No applicable forms returned
**Solution**:
- Verify rules exist for the jurisdiction/bindStage/tenant combination
- Check context data matches rule conditions
- Verify rules are active in rule-engine-api

### Issue: Slow performance
**Solution**:
- Check rule-engine-api performance
- Implement caching in calling service
- Use async evaluation if possible
- Review rule complexity

## Building and Publishing

### Build Locally
```bash
cd rules-service-provider
mvn clean package -DskipTests
```

### Install to Local Repository
```bash
mvn install
```

### Publish to Remote Repository
```bash
mvn deploy
```

## Dependencies

- Spring Boot 3.5.0
- Spring Web (RestTemplate)
- Jackson (JSON processing)
- Lombok (Code generation)

## Version History

| Version | Date | Changes |
|---------|------|---------|
| 1.0.0 | Jan 2026 | Initial release |

## Support

For issues or questions:
1. Check this README
2. Review example usages in integration tests
3. Check logs with DEBUG level enabled
4. Verify rule-engine-api is running and responsive

## License

[Your License Here]

---

**Rules Service Provider** - Simplifying rule evaluation across your microservices ecosystem.
