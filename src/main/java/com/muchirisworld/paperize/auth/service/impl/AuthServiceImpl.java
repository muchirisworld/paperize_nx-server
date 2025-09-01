package com.muchirisworld.paperize.auth.service.impl;

import com.muchirisworld.paperize.DTO.CreateUser;
import com.muchirisworld.paperize.DTO.SignInRequest;
import com.muchirisworld.paperize.DTO.UserResponse;
import com.muchirisworld.paperize.auth.service.AuthService;
import com.muchirisworld.paperize.model.User;
import com.muchirisworld.paperize.users.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserService userService;

    @Override
    public UserResponse.AuthResponse signUp(
            HttpServletRequest request,
            HttpServletResponse response, CreateUser user
    ) {
        User newUser = userService.createUser(user);
        return null;
    }

    @Override
    public UserResponse.AuthResponse signIn(
            HttpServletRequest request,
            HttpServletResponse response, SignInRequest user
    ) {
        return null;
    }
}
