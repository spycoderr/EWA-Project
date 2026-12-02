package com.example.expenseapproval.website.dto;

import com.example.expenseapproval.database.model.ApprovalAction;
import com.example.expenseapproval.database.model.ApprovalActionType;

import java.time.LocalDateTime;

/** A single history entry returned to the frontend. */
public record HistoryResponseDto(
        ApprovalActionType action, String actorName, String comment, LocalDateTime actedAt) {
    public static HistoryResponseDto from(ApprovalAction action) {
        return new HistoryResponseDto(
                action.getAction(),
                action.getActedBy().getName(),
                action.getComment(),
                action.getActedAt());
    }
}
