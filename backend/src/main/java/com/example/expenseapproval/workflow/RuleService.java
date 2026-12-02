package com.example.expenseapproval.workflow;

import com.example.expenseapproval.database.model.AppUser;
import com.example.expenseapproval.database.model.ApprovalRule;
import com.example.expenseapproval.database.model.Role;
import com.example.expenseapproval.database.repository.ApprovalRuleRepository;
import com.example.expenseapproval.login.AuthService;
import com.example.expenseapproval.website.dto.RuleResponseDto;
import com.example.expenseapproval.website.dto.UpdateRuleRequestDto;
import com.example.expenseapproval.website.exception.ApiException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Lets an Admin read or update their own company's threshold. */
@Service
public class RuleService {
    private final ApprovalRuleRepository rules;

    public RuleService(ApprovalRuleRepository rules) {
        this.rules = rules;
    }

    @Transactional(readOnly = true)
    public RuleResponseDto getRule(AppUser user) {
        ApprovalRule rule = ownRule(user);
        return new RuleResponseDto(user.getCompany().getName(), rule.getFinanceThreshold());
    }

    @Transactional
    public RuleResponseDto updateRule(AppUser user, UpdateRuleRequestDto body) {
        ApprovalRule rule = ownRule(user);
        rule.setFinanceThreshold(body.financeThreshold());
        rules.save(rule);
        return new RuleResponseDto(user.getCompany().getName(), rule.getFinanceThreshold());
    }

    private ApprovalRule ownRule(AppUser user) {
        AuthService.requireRole(user, Role.ADMIN);
        return rules.findByCompanyId(user.getCompany().getId())
                .orElseThrow(
                        () ->
                                new ApiException(
                                        HttpStatus.NOT_FOUND, "Company approval rule not found."));
    }
}
