package com.muchirisworld.paperize.users.service.impl;

import com.muchirisworld.paperize.DTO.CreateUser;
import com.muchirisworld.paperize.DTO.UpdateUser;
import com.muchirisworld.paperize.model.User;
import com.muchirisworld.paperize.users.repository.UserRepository;
import com.muchirisworld.paperize.users.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public User createUser(CreateUser user) {
        return userRepository.createUser(user);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userRepository.findById(id);
    }

    @Override
    public Optional<User> updateUser(UUID id, UpdateUser dto) {
        return userRepository.updateUser(id, dto);
    }
}
