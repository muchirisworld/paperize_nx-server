package com.muchirisworld.paperize.users.service;

import com.muchirisworld.paperize.DTO.CreateUser;
import com.muchirisworld.paperize.DTO.UpdateUser;
import com.muchirisworld.paperize.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserService {

    User createUser(CreateUser user);
    Optional<User> findById(UUID id);
    Optional<User> findByEmail(String email);
    Optional<User> updateUser(UUID id, UpdateUser dto);
}
