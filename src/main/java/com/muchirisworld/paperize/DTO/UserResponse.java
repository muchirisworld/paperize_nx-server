package com.muchirisworld.paperize.DTO;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class UserResponse {

    private UUID userId;
    private String email;
    private String firstName;
    private String surname;

    public record AuthResponse(UserResponse user, String token) {}

}
