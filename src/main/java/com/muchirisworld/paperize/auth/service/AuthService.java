package com.muchirisworld.paperize.auth.service;

import com.muchirisworld.paperize.DTO.AuthResponse;
import com.muchirisworld.paperize.DTO.CreateUser;
import com.muchirisworld.paperize.DTO.SignInRequest;
import com.muchirisworld.paperize.DTO.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {

    AuthResponse signUp(CreateUser user);

    AuthResponse signIn(SignInRequest user);

    void signOut(HttpServletRequest request, HttpServletResponse response);

    UserResponse getCurrentUser();
}
