package com.example.expenseapproval.website.controller;

import com.example.expenseapproval.login.AuthService;
import com.example.expenseapproval.website.dto.CreateExpenseRequestDto;
import com.example.expenseapproval.website.dto.ExpenseResponseDto;
import com.example.expenseapproval.website.dto.HistoryResponseDto;
import com.example.expenseapproval.website.dto.ReviewRequestDto;
import com.example.expenseapproval.workflow.ExpenseService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** HTTP endpoints for expense submission, viewing and review. */
@RestController
@RequestMapping("/api/requests")
public class ExpenseController {
    private final AuthService auth;
    private final ExpenseService expenses;

    public ExpenseController(AuthService auth, ExpenseService expenses) {
        this.auth = auth;
        this.expenses = expenses;
    }

    @GetMapping
    public List<ExpenseResponseDto> list(HttpServletRequest request) {
        return expenses.listVisibleRequests(auth.currentUser(request.getSession(false)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponseDto create(
            @Valid @RequestBody CreateExpenseRequestDto body, HttpServletRequest request) {
        return expenses.createRequest(auth.currentUser(request.getSession(false)), body);
    }

    @GetMapping("/{id}")
    public ExpenseResponseDto detail(@PathVariable Long id, HttpServletRequest request) {
        return expenses.getRequest(auth.currentUser(request.getSession(false)), id);
    }

    @GetMapping("/{id}/history")
    public List<HistoryResponseDto> history(@PathVariable Long id, HttpServletRequest request) {
        return expenses.getHistory(auth.currentUser(request.getSession(false)), id);
    }

    @PostMapping("/{id}/approve")
    public ExpenseResponseDto approve(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) ReviewRequestDto body,
            HttpServletRequest request) {
        return expenses.approve(
                auth.currentUser(request.getSession(false)),
                id,
                body == null ? null : body.comment());
    }

    @PostMapping("/{id}/reject")
    public ExpenseResponseDto reject(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequestDto body,
            HttpServletRequest request) {
        return expenses.reject(auth.currentUser(request.getSession(false)), id, body.comment());
    }
}
