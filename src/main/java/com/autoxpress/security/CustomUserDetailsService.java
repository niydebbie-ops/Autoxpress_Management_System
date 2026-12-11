
package com.autoxpress.security;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final JdbcTemplate jdbcTemplate;

    public CustomUserDetailsService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        String sql = """
                SELECT username, password_hash, role, account_status
                FROM users
                WHERE username = ?
                """;

        return jdbcTemplate.query(sql, resultSet -> {

            if (!resultSet.next()) {
                throw new UsernameNotFoundException(
                        "User not found: " + username
                );
            }

            String databaseUsername = resultSet.getString("username");
            String passwordHash = resultSet.getString("password_hash");
            String role = resultSet.getString("role");
            String status = resultSet.getString("account_status");

            return User.withUsername(databaseUsername)
                    .password(passwordHash)
                    .roles(role.toUpperCase())
                    .disabled(!"Active".equalsIgnoreCase(status))
                    .build();

        }, username);
    }
}
