package com.example.expenseapproval.database.repository;

import com.example.expenseapproval.database.model.ApprovalAction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Saves approval actions and reads them in chronological order. */
public interface ApprovalActionRepository extends JpaRepository<ApprovalAction, Long> {
    List<ApprovalAction> findByRequestIdOrderByActedAtAscIdAsc(Long requestId);
}
