package com.example.expenseapproval.website.dto;

import java.math.BigDecimal;

/** The company name and current Finance threshold returned to the browser. */
public record RuleResponseDto(String companyName, BigDecimal financeThreshold) {}
