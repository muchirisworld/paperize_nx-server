package com.muchirisworld.paperize.auth.service;

import com.muchirisworld.paperize.DTO.CreateUser;
import com.muchirisworld.paperize.DTO.SignInRequest;
import com.muchirisworld.paperize.DTO.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {

    UserResponse.AuthResponse signUp(
            HttpServletRequest request,
            HttpServletResponse response,
            CreateUser user
    );

    UserResponse.AuthResponse signIn(
            HttpServletRequest request,
            HttpServletResponse response,
            SignInRequest user
    );

}
