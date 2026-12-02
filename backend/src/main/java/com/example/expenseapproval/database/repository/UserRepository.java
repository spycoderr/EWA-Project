package com.example.expenseapproval.database.repository;

import com.example.expenseapproval.database.model.AppUser;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Looks up and saves users, including email lookup for login. */
public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmailIgnoreCase(String email);
}
