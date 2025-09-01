package com.muchirisworld.paperize.auth.controllers;


import com.muchirisworld.paperize.DTO.CreateUser;
import com.muchirisworld.paperize.DTO.SignInRequest;
import com.muchirisworld.paperize.DTO.UserResponse;
import com.muchirisworld.paperize.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // POST /auth/sign-up → Register a new user (email/password or OAuth).
    @PostMapping("/sign-up/")
    public ResponseEntity<UserResponse> signUp(
            HttpServletRequest request,
            HttpServletResponse response,
            @RequestBody CreateUser user
    ) {
        UserResponse.AuthResponse authResponse = authService.signUp(request, response, user);
        return new ResponseEntity<>(authResponse.user(), HttpStatus.CREATED);
    }

    // POST /auth/sign-in → Login with email/password.
    @PostMapping("/sign-in/")
    public ResponseEntity<UserResponse> signIn(
            HttpServletRequest request,
            HttpServletResponse response,
            @RequestBody SignInRequest user
    ) {
        UserResponse.AuthResponse authResponse = authService.signIn(request, response, user);
        return new ResponseEntity<>(authResponse.user(), HttpStatus.CREATED);
    }

    // TODO: POST /auth/refresh → Refresh JWT using refresh token.

    // TODO: POST /auth/sign-out → Revoke tokens (blacklist optional).

    // TODO: POST /auth/verify → Submit verification code.

    // TODO: GET /auth/verify/{code} → One-click verification via email link.

    // TODO: POST /auth/resend-verification → Resend verification code.

    // TODO: POST /auth/forgot-password → Request reset link/code.

    // TODO: POST /auth/reset-password → Reset password with code/token.

    // TODO: POST /auth/change-password → Authenticated user changes password.

    // TODO: POST /auth/force-password-change → Triggered when must_change_password=true.
}
