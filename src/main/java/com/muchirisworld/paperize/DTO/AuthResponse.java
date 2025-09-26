package com.muchirisworld.paperize.DTO;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record AuthResponse(
        @JsonProperty("user") UserResponse user,
        @JsonProperty("token") String token
) {}
