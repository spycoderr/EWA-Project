package com.example.expenseapproval.login.dto;

import com.example.expenseapproval.database.model.AppUser;
import com.example.expenseapproval.database.model.Role;

/** User details returned to the browser, without the password hash. */
public record CurrentUserDto(Long id, String name, String email, Role role, String companyName) {
    public static CurrentUserDto from(AppUser user) {
        return new CurrentUserDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCompany().getName());
    }
}
