package com.example.expenseapproval.login;

import com.example.expenseapproval.database.model.AppUser;
import com.example.expenseapproval.database.model.Role;
import com.example.expenseapproval.database.repository.UserRepository;
import com.example.expenseapproval.website.exception.ApiException;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/** Verifies credentials and checks the user stored in the server session. */
@Service
public class AuthService {
    private final UserRepository users;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository users, BCryptPasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public AppUser login(String email, String password) {
        AppUser user =
                users.findByEmailIgnoreCase(email.trim())
                        .orElseThrow(
                                () ->
                                        new ApiException(
                                                HttpStatus.UNAUTHORIZED,
                                                "Invalid email or password."));
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }
        return user;
    }

    public AppUser currentUser(HttpSession session) {
        if (session == null || !(session.getAttribute("USER_ID") instanceof Long userId)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Please log in to continue.");
        }
        return users.findById(userId)
                .orElseThrow(
                        () -> new ApiException(HttpStatus.UNAUTHORIZED, "Please log in again."));
    }

    public void logout(HttpSession session) {
        currentUser(session);
        session.invalidate();
    }

    public static void requireRole(AppUser user, Role role) {
        if (user.getRole() != role) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your role cannot perform this action.");
        }
    }
}
