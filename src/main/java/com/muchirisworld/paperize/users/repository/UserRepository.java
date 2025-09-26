package com.muchirisworld.paperize.users.repository;

import com.muchirisworld.paperize.DTO.CreateUser;
import com.muchirisworld.paperize.DTO.UpdateUser;
import com.muchirisworld.paperize.model.User;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Repository;

import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedTemplate = namedTemplate;
    }

    public User createUser(CreateUser user) {
        String sql = """
                INSERT INTO users (first_name, surname, email, password_hash)
                VALUES (:firstName, :surname, :email, :password)
                RETURNING id
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("firstName", user.getFirstName())
                .addValue("surname", user.getSurname())
                .addValue("email", user.getEmail())
                .addValue("password", user.getPassword());

        UUID newUserId = namedTemplate.queryForObject(sql, params, UUID.class);
        return findById(newUserId)
                .orElseThrow(() -> new RuntimeException("Failed to find newly created user"));
    }

    public Optional<User> findById(UUID id) {
        String sql = "SELECT * FROM users_with_roles WHERE id = ?";

        try {
            User user = jdbcTemplate.queryForObject(sql, new UserRowMapper(), id);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Optional<User> updateUser(UUID id, UpdateUser dto) {
        StringBuilder sql = new StringBuilder("UPDATE users SET ");
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("id", id);

        List<String> updates = new ArrayList<>();

        if (dto.getFirstName() != null) {
            updates.add("first_name = :firstName");
            params.addValue("firstName", dto.getFirstName());
        }
        if (dto.getSurname() != null) {
            updates.add("surname = :surname");
            params.addValue("surname", dto.getSurname());
        }
        if (dto.getEmail() != null) {
            updates.add("email = :email");
            params.addValue("email", dto.getEmail());
        }

        sql.append(String.join(", ", updates));
        sql.append(" WHERE id = :id RETURNING id");

        try {
            UUID userId = namedTemplate.queryForObject(sql.toString(), params, UUID.class);
            return findById(userId);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Optional<User> findUserByEmail(String email) {
        String sql = "SELECT * FROM users_with_roles WHERE email = ?";

        try {
            return Optional.ofNullable(
                    jdbcTemplate.queryForObject(sql, new UserRowMapper(), email)
            );
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    private static class UserRowMapper implements RowMapper<User> {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            Array rolesArray = rs.getArray("roles");
            Set<GrantedAuthority> authorities = new HashSet<>();
            if (rolesArray != null) {
                String[] roles = (String[]) rolesArray.getArray();
                for (String role : roles) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));
                }
            }

            return User.builder()
                    .id(UUID.fromString(rs.getString("id")))
                    .firstName(rs.getString("first_name"))
                    .surname(rs.getString("surname"))
                    .email(rs.getString("email"))
                    .passwordHash(rs.getString("password_hash"))
                    .isActive(rs.getBoolean("is_active"))
                    .mustChangePw(rs.getBoolean("must_change_pw"))
                    .createdAt(rs.getTimestamp("created_at"))
                    .updatedAt(rs.getTimestamp("updated_at"))
                    .authorities(authorities)
                    .build();
        }
    }
}
