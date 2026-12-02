package com.example.expenseapproval;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Starts the Spring Boot backend and its embedded web server. */
@SpringBootApplication
public class ExpenseApprovalApplication {
    public static void main(String[] args) {
        SpringApplication.run(ExpenseApprovalApplication.class, args);
    }
}
