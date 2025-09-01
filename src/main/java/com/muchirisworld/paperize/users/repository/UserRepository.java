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

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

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
                RETURNING *
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("firstName", user.getFirstName())
                .addValue("surname", user.getSurname())
                .addValue("email", user.getEmail())
                .addValue("password", user.getPassword());

        return namedTemplate.queryForObject(sql, params, new UserRowMapper());
    }

    public Optional<User> findById(UUID id) {
        String sql = """
            SELECT * FROM users 
            WHERE id = ?
            """;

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
        sql.append(" WHERE id = :id RETURNING *");

        try {
            User user = namedTemplate.queryForObject(sql.toString(), params, new UserRowMapper());
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public User findUserAndRolesByEmail(String email) {
        // Run query
        List<User> results = jdbcTemplate.query(
                """
                        SELECT 
                            u.id,
                            u.first_name,
                            u.surname,
                            u.email,
                            u.password_hash,
                            u.is_active,
                            u.must_change_pw,
                            u.created_at,
                            u.updated_at,
                            r.name AS role_name
                        FROM users u
                        LEFT JOIN user_roles ur ON ur.user_id = u.id
                        LEFT JOIN roles r ON ur.role_id = r.id
                        WHERE u.email = ?
                        """,
                (rs, rowNum) -> {
                    // Row mapper: each row might have one role
                    UUID id = UUID.fromString(rs.getString("id"));
                    String firstName = rs.getString("first_name");
                    String surname = rs.getString("surname");
                    String emailAddr = rs.getString("email");
                    String passwordHash = rs.getString("password_hash");
                    boolean isActive = rs.getBoolean("is_active");
                    boolean mustChangePw = rs.getBoolean("must_change_pw");
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    Timestamp updatedAt = rs.getTimestamp("updated_at");
                    String roleName = rs.getString("role_name");

                    // Build a partial user — we'll merge roles later
                    return User.builder()
                            .id(id)
                            .firstName(firstName)
                            .surname(surname)
                            .email(emailAddr)
                            .passwordHash(passwordHash)
                            .isActive(isActive)
                            .mustChangePw(mustChangePw)
                            .createdAt(createdAt)
                            .updatedAt(updatedAt)
                            .authorities(roleName == null ? Set.of() : Set.of(new SimpleGrantedAuthority("ROLE_" + roleName.toUpperCase())))
                            .build();
                },
                email
        );

        // Merge roles from rows into a single user object
        User base = results.getFirst();
        Set<String> roles = results.stream()
                .flatMap(u -> u.getAuthorities().stream().map(GrantedAuthority::getAuthority))
                .map(auth -> auth.replace("ROLE_", ""))
                .collect(Collectors.toSet());

        return new User(
                base.getId(),
                base.getFirstName(),
                base.getSurname(),
                base.getEmail(),
                base.getPassword(),
                base.isActive(),
                base.isMustChangePw(),
                base.getCreatedAt(),
                base.getUpdatedAt(),
                roles
        );
    }

    private static class UserRowMapper implements RowMapper<User> {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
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
                    .build();
        }
    }
}
