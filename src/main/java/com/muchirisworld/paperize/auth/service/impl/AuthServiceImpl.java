package com.muchirisworld.paperize.auth.service.impl;

import com.muchirisworld.paperize.DTO.AuthResponse;
import com.muchirisworld.paperize.DTO.CreateUser;
import com.muchirisworld.paperize.DTO.SignInRequest;
import com.muchirisworld.paperize.DTO.UserResponse;
import com.muchirisworld.paperize.auth.JwtUtil;
import com.muchirisworld.paperize.auth.service.AuthService;
import com.muchirisworld.paperize.model.User;
import com.muchirisworld.paperize.users.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final UserService userService;
    private final JwtUtil jwtUtil;

    SecurityContextLogoutHandler logoutHandler = new SecurityContextLogoutHandler();

    @Override
    public AuthResponse signUp(CreateUser user) {
        User newUser = userService.createUser(user);
        User userDetails = (User) userDetailsService.loadUserByUsername(newUser.getUsername());

        Authentication authToken = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(authToken);
        String token = jwtUtil.generateToken(authToken);

        return AuthResponse.builder()
                .user(
                        UserResponse.builder()
                                .email(userDetails.getEmail())
                                .userId(userDetails.getId())
                                .firstName(userDetails.getFirstName())
                                .surname(userDetails.getSurname())
                                .build()
                )
                .token(token)
                .build();
    }

    @Override
    public AuthResponse signIn(SignInRequest user) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        user.getEmail(),
                        user.getPassword()
                )
        );

        User userDetails = (User) userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(authentication);

        return AuthResponse.builder()
                .user(
                        UserResponse.builder()
                                .email(userDetails.getEmail())
                                .userId(userDetails.getId())
                                .firstName(userDetails.getFirstName())
                                .surname(userDetails.getSurname())
                                .build()
                )
                .token(token)
                .build();
    }

    @Override
    public void signOut(HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        this.logoutHandler.logout(request, response, authentication);
    }

    @Override
    public UserResponse getCurrentUser() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return UserResponse.builder()
                .userId(user.getId())
                .firstName(user.getFirstName())
                .surname(user.getSurname())
                .email(user.getEmail())
                .build();
    }
}
