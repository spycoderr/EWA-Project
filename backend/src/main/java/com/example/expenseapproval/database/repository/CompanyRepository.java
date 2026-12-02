package com.example.expenseapproval.database.repository;

import com.example.expenseapproval.database.model.Company;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Looks up and saves companies through Spring Data JPA. */
public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByName(String name);
}
