package com.example.expenseapproval.database.repository;

import com.example.expenseapproval.database.model.ApprovalRule;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Reads and saves each company's approval threshold. */
public interface ApprovalRuleRepository extends JpaRepository<ApprovalRule, Long> {
    Optional<ApprovalRule> findByCompanyId(Long companyId);
}
