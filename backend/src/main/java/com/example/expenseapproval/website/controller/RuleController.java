package com.example.expenseapproval.website.controller;

import com.example.expenseapproval.login.AuthService;
import com.example.expenseapproval.website.dto.RuleResponseDto;
import com.example.expenseapproval.website.dto.UpdateRuleRequestDto;
import com.example.expenseapproval.workflow.RuleService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** HTTP endpoints for the current company's approval threshold. */
@RestController
@RequestMapping("/api/rules")
public class RuleController {
    private final AuthService auth;
    private final RuleService rules;

    public RuleController(AuthService auth, RuleService rules) {
        this.auth = auth;
        this.rules = rules;
    }

    @GetMapping
    public RuleResponseDto get(HttpServletRequest request) {
        return rules.getRule(auth.currentUser(request.getSession(false)));
    }

    @PutMapping
    public RuleResponseDto update(
            @Valid @RequestBody UpdateRuleRequestDto body, HttpServletRequest request) {
        return rules.updateRule(auth.currentUser(request.getSession(false)), body);
    }
}
