package com.example.expenseapproval.database.model;

/** The allowed stages of an expense request. */
public enum RequestStatus {
    PENDING_MANAGER,
    PENDING_FINANCE,
    APPROVED,
    REJECTED
}
