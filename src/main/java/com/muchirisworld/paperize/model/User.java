package com.muchirisworld.paperize.model;

import lombok.Builder;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.sql.Timestamp;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Data
@Builder
public class User implements UserDetails {

    private UUID id;
    private String firstName;
    private String surname;
    private String email;
    private String passwordHash;
    private boolean isActive;
    private boolean mustChangePw;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private final Collection<? extends GrantedAuthority> authorities;

    public User(
            UUID id,
            String firstName,
            String surname,
            String email,
            String passwordHash,
            boolean isActive,
            boolean mustChangePw,
            Timestamp createdAt,
            Timestamp updatedAt,
            Set<String> roles
    ) {
        this.id = id;
        this.firstName = firstName;
        this.surname = surname;
        this.email = email;
        this.passwordHash = passwordHash;
        this.isActive = isActive;
        this.mustChangePw = mustChangePw;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.authorities = roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .collect(Collectors.toSet());
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return !mustChangePw;
    }

    @Override
    public boolean isEnabled() {
        return isActive;
    }
}
