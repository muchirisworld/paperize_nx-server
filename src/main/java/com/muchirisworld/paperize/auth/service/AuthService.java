package com.muchirisworld.paperize.auth.service;

import com.muchirisworld.paperize.DTO.AuthResponse;
import com.muchirisworld.paperize.DTO.CreateUser;
import com.muchirisworld.paperize.DTO.SignInRequest;

public interface AuthService {

    AuthResponse signUp(CreateUser user);

    AuthResponse signIn(SignInRequest user);

}
