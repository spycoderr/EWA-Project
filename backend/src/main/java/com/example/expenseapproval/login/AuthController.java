package com.example.expenseapproval.login;

import com.example.expenseapproval.database.model.AppUser;
import com.example.expenseapproval.login.dto.CurrentUserDto;
import com.example.expenseapproval.login.dto.LoginRequestDto;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** HTTP endpoints for signing in, checking the session and signing out. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/login")
    public CurrentUserDto login(
            @Valid @RequestBody LoginRequestDto body, HttpServletRequest request) {
        AppUser user = auth.login(body.email(), body.password());
        HttpSession session = request.getSession();
        // Keep the user ID on the server; the browser receives a session cookie.
        request.changeSessionId();
        session.setAttribute("USER_ID", user.getId());
        return CurrentUserDto.from(user);
    }

    @GetMapping("/me")
    public CurrentUserDto me(HttpServletRequest request) {
        return CurrentUserDto.from(auth.currentUser(request.getSession(false)));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        auth.logout(request.getSession(false));
    }
}
