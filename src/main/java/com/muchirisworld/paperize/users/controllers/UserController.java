package com.muchirisworld.paperize.users.controllers;

import com.muchirisworld.paperize.DTO.CreateUser;
import com.muchirisworld.paperize.DTO.UpdateUser;
import com.muchirisworld.paperize.DTO.UserResponse;
import com.muchirisworld.paperize.auth.service.AuthService;
import com.muchirisworld.paperize.model.User;
import com.muchirisworld.paperize.users.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    // Create a new user (admin functionality, not signup).
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody CreateUser user) {
        try {
            User createdUser = userService.createUser(user);
            return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    // GET /users/{id} → Get a single user by ID (admin-only or self).
    @GetMapping("/{id}/")
    public ResponseEntity<User> getUserById(@PathVariable String id) {
        Optional<User> user = userService.findById(UUID.fromString(id));
        return user.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /users/{email} → Get a single user by Email.
    @GetMapping("/by-mail/{email}/")
    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
        Optional<User> user = userService.findByEmail(email);
        return user.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // PATCH /users/{id} → Update user (admin functionality, or self with constraints).
    @PatchMapping("/{id}/")
    public ResponseEntity<User> updateUser(
            @PathVariable String id,
            @RequestBody UpdateUser dto
    ) {
        Optional<User> updatedUser = userService.updateUser(UUID.fromString(id), dto);
        return updatedUser.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // TODO: DELETE /users/{id} → Delete/deactivate user (admin-only).

    // TODO: GET /users/me → Get logged-in user details.
    @GetMapping("/me/")
    public ResponseEntity<UserResponse> getCurrentUser() {
        UserResponse user = authService.getCurrentUser();
        return new ResponseEntity<>(user, HttpStatus.OK);
    }
}
