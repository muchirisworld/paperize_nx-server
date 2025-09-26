package com.muchirisworld.paperize.auth.controllers;


import com.muchirisworld.paperize.DTO.AuthResponse;
import com.muchirisworld.paperize.DTO.CreateUser;
import com.muchirisworld.paperize.DTO.SignInRequest;
import com.muchirisworld.paperize.DTO.UserResponse;
import com.muchirisworld.paperize.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Value("${app.jwt.expiration}")
    private int jwtExpiration;

    // POST /auth/sign-up → Register a new user (email/password or OAuth).
    @PostMapping("/sign-up/")
    public ResponseEntity<UserResponse> signUp(
            HttpServletRequest request,
            HttpServletResponse response,
            @RequestBody CreateUser user
    ) {
        AuthResponse authResponse = authService.signUp(user);

        ResponseCookie authToken = ResponseCookie.from("auth_token", authResponse.token())
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(jwtExpiration)
                .sameSite("Lax")
                .build();

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(HttpHeaders.SET_COOKIE, authToken.toString());

        return new ResponseEntity<>(authResponse.user(), httpHeaders, HttpStatus.CREATED);
    }

    // POST /auth/sign-in → Login with email/password.
    @PostMapping("/sign-in/")
    public ResponseEntity<UserResponse> signIn(
            HttpServletRequest request,
            HttpServletResponse response,
            @RequestBody SignInRequest user
    ) {
        AuthResponse authResponse = authService.signIn(user);

        ResponseCookie authToken = ResponseCookie.from("auth_token", authResponse.token())
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(jwtExpiration)
                .sameSite("Lax")
                .build();

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(HttpHeaders.SET_COOKIE, authToken.toString());

        return new ResponseEntity<>(authResponse.user(), httpHeaders, HttpStatus.OK);
    }

    // TODO: POST /auth/refresh → Refresh JWT using refresh token.

    // TODO: POST /auth/sign-out → Revoke tokens (blacklist optional).
    @GetMapping("/sign-out/")
    public ResponseEntity<?> signOut(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        authService.signOut(request, response);
        return ResponseEntity.ok().build();
    }

    // TODO: POST /auth/verify → Submit verification code.

    // TODO: GET /auth/verify/{code} → One-click verification via email link.

    // TODO: POST /auth/resend-verification → Resend verification code.

    // TODO: POST /auth/forgot-password → Request reset link/code.

    // TODO: POST /auth/reset-password → Reset password with code/token.

    // TODO: POST /auth/change-password → Authenticated user changes password.

    // TODO: POST /auth/force-password-change → Triggered when must_change_password=true.
}
