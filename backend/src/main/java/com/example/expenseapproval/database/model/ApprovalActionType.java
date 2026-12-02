package com.example.expenseapproval.database.model;

/** The events recorded in approval history. */
public enum ApprovalActionType {
    SUBMITTED,
    MANAGER_APPROVED,
    MANAGER_REJECTED,
    FINANCE_APPROVED,
    FINANCE_REJECTED
}
