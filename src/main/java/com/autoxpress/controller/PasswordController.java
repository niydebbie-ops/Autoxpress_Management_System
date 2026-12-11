
package com.autoxpress.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/account")
public class PasswordController {

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    public PasswordController(
            JdbcTemplate jdbcTemplate,
            PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    // Get the currently logged-in user's information
    @GetMapping("/me")
    public ResponseEntity<Map<String, String>> getCurrentUser(
            Authentication authentication) {

        String sql = """
                SELECT u.username, u.role,
                       COALESCE(NULLIF(CONCAT_WS(' ', e.first_name, e.last_name), ''), u.username) AS full_name
                FROM users u
                LEFT JOIN employees e ON e.employee_id = u.employee_id
                WHERE username = ?
                """;

        Map<String, Object> user = jdbcTemplate.queryForMap(
                sql,
                authentication.getName()
        );

        return ResponseEntity.ok(
                Map.of(
                        "username", user.get("username").toString(),
                        "fullName", user.get("full_name").toString(),
                        "role", user.get("role").toString()
                )
        );
    }

    // Change the currently logged-in user's password
    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @RequestBody PasswordChangeRequest request,
            Authentication authentication) {

        if (request.newPassword() == null ||
                request.newPassword().length() < 6) {

            return ResponseEntity.badRequest().body(
                    Map.of("message",
                            "Password must contain at least 6 characters.")
            );
        }

        String sql = """
                SELECT password_hash
                FROM users
                WHERE username = ?
                """;

        String storedHash = jdbcTemplate.queryForObject(
                sql,
                String.class,
                authentication.getName()
        );

        if (request.currentPassword() == null ||
                !passwordEncoder.matches(
                        request.currentPassword(), storedHash)) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("message", "Current password is incorrect.")
            );
        }

        String newHash = passwordEncoder.encode(request.newPassword());

        jdbcTemplate.update(
                "UPDATE users SET password_hash = ? WHERE username = ?",
                newHash,
                authentication.getName()
        );

        return ResponseEntity.ok(
                Map.of("message", "Password changed successfully.")
        );
    }

    public record PasswordChangeRequest(
            String currentPassword,
            String newPassword) {
    }
}
