package com.muchirisworld.paperize.users.controllers.repository;

import com.muchirisworld.paperize.DTO.CreateUser;
import com.muchirisworld.paperize.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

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
                VALUES (:firstname, :surname, :email, :password)
                RETURNING *
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("firstName", user.getFirstName())
                .addValue("surname", user.getSurname())
                .addValue("email", user.getEmail())
                .addValue("password_hash", user.getPassword());

        return namedTemplate.queryForObject(sql, params, new UserRowMapper());
    }

    private static class UserRowMapper implements RowMapper<User> {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User user = User.builder()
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
            return null;
        }
    }
}
