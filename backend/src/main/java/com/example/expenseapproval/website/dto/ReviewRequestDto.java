package com.example.expenseapproval.website.dto;

import jakarta.validation.constraints.Size;

/** The optional approval comment or required rejection reason. */
public record ReviewRequestDto(
        @Size(max = 500, message = "Review comment cannot exceed 500 characters.")
                String comment) {}
