package com.example.expenseapproval.website.dto;

import com.example.expenseapproval.database.model.ExpenseRequest;
import com.example.expenseapproval.database.model.RequestStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** The expense details returned to the frontend. */
public record ExpenseResponseDto(
        Long id,
        String title,
        String description,
        BigDecimal amount,
        RequestStatus status,
        boolean requiresFinance,
        String createdByName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
    public static ExpenseResponseDto from(ExpenseRequest request) {
        return new ExpenseResponseDto(
                request.getId(),
                request.getTitle(),
                request.getDescription(),
                request.getAmount(),
                request.getStatus(),
                request.isRequiresFinance(),
                request.getCreatedBy().getName(),
                request.getCreatedAt(),
                request.getUpdatedAt());
    }
}
