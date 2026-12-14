
package com.autoxpress.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/users")
public class UserManagementController {

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    private final Set<String> allowedRoles =
            Set.of("Manager", "Salesperson");

    public UserManagementController(
            JdbcTemplate jdbcTemplate,
            PasswordEncoder passwordEncoder) {

        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    // ==========================================
    // GET ALL USERS
    // ==========================================

    @GetMapping
    public List<Map<String, Object>> getAllUsers() {

        String sql = """
                SELECT
                    u.user_id,
                    e.employee_id,
                    e.first_name,
                    e.last_name,
                    e.phone,
                    e.email,
                    e.job_title,
                    e.hire_date,
                    e.salary,
                    u.username,
                    u.role,
                    u.account_status
                FROM users u
                LEFT JOIN employees e
                    ON u.employee_id = e.employee_id
                ORDER BY u.user_id ASC
                """;

        return jdbcTemplate.queryForList(sql);
    }

    // ==========================================
    // REGISTER NEW USER
    // ==========================================

    @PostMapping("/register")
    @Transactional
    public ResponseEntity<Map<String, Object>> registerUser(
            @RequestBody RegisterUserRequest request) {

        if (request.firstName() == null ||
                request.firstName().isBlank() ||
                request.lastName() == null ||
                request.lastName().isBlank() ||
                request.username() == null ||
                request.username().isBlank()) {

            return ResponseEntity.badRequest().body(
                    Map.of("message",
                            "First name, last name and username are required.")
            );
        }

        if (request.password() == null ||
                request.password().length() < 6) {

            return ResponseEntity.badRequest().body(
                    Map.of("message",
                            "Password must contain at least 6 characters.")
            );
        }

        if (request.role() == null || !allowedRoles.contains(request.role())) {

            return ResponseEntity.badRequest().body(
                    Map.of("message",
                            "Only Manager or Salesperson accounts can be created.")
            );
        }

        Integer usernameCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE username = ?",
                Integer.class,
                request.username().trim()
        );

        if (usernameCount != null && usernameCount > 0) {

            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of("message", "This username already exists.")
            );
        }

        Date hireDate = null;
        BigDecimal salary = null;

        try {
            if (request.hireDate() != null &&
                    !request.hireDate().isBlank()) {

                hireDate = Date.valueOf(
                        LocalDate.parse(request.hireDate())
                );
            }

            if (request.salary() != null &&
                    !request.salary().isBlank()) {

                salary = new BigDecimal(request.salary());

                if (salary.signum() < 0) {
                    throw new IllegalArgumentException();
                }
            }

        } catch (RuntimeException exception) {

            return ResponseEntity.badRequest().body(
                    Map.of("message",
                            "Enter a valid hire date and non-negative salary.")
            );
        }

        KeyHolder keyHolder = new GeneratedKeyHolder();

        Date finalHireDate = hireDate;
        BigDecimal finalSalary = salary;

        jdbcTemplate.update(connection -> {

            PreparedStatement statement = connection.prepareStatement(
                    """
                    INSERT INTO employees
                    (first_name, last_name, phone, email,
                     job_title, hire_date, salary)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """,
                    Statement.RETURN_GENERATED_KEYS
            );

            statement.setString(1, request.firstName().trim());
            statement.setString(2, request.lastName().trim());
            statement.setString(3, request.phone());
            statement.setString(4, request.email());
            statement.setString(5, request.jobTitle());

            statement.setDate(6, finalHireDate);
            statement.setBigDecimal(7, finalSalary);

            return statement;

        }, keyHolder);

        if (keyHolder.getKey() == null) {
            throw new IllegalStateException(
                    "Could not create employee record."
            );
        }

        int employeeId = keyHolder.getKey().intValue();

        String passwordHash =
                passwordEncoder.encode(request.password());

        jdbcTemplate.update(
                """
                INSERT INTO users
                (employee_id, username, password_hash,
                 role, account_status)
                VALUES (?, ?, ?, ?, 'Active')
                """,
                employeeId,
                request.username().trim(),
                passwordHash,
                request.role()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "message", "Employee and user account created successfully.",
                        "employeeId", employeeId,
                        "username", request.username().trim(),
                        "role", request.role()
                )
        );
    }

    // ==========================================
    // UPDATE USER ACCOUNT (ADMIN ONLY VIA SECURITY CONFIG)
    // ==========================================

    @PutMapping("/{userId}")
    @Transactional
    public ResponseEntity<Map<String, String>> updateUser(
            @PathVariable int userId,
            @RequestBody UpdateUserRequest request,
            Authentication authentication) {

        if (request.firstName() == null || request.firstName().isBlank()
                || request.lastName() == null || request.lastName().isBlank()
                || request.username() == null || request.username().isBlank()
                || request.role() == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "First name, last name, username and a valid role are required."));
        }

        Integer duplicateUsername = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE username = ? AND user_id <> ?",
                Integer.class, request.username().trim(), userId);
        if (duplicateUsername != null && duplicateUsername > 0) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of("message", "This username already exists."));
        }

        UserRow existing;
        try {
            existing = jdbcTemplate.queryForObject(
                    "SELECT employee_id, username, role FROM users WHERE user_id = ?",
                    (rs, rowNum) -> new UserRow(
                            rs.getObject("employee_id", Integer.class), rs.getString("username"),
                            rs.getString("role")), userId);
        } catch (org.springframework.dao.EmptyResultDataAccessException exception) {
            return ResponseEntity.notFound().build();
        }

        boolean keepingExistingAdmin = "Admin".equals(existing.role())
                && "Admin".equals(request.role());
        if ("Admin".equals(existing.role())
                && authentication != null
                && existing.username().equals(authentication.getName())
                && !keepingExistingAdmin) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "The current Admin account cannot be downgraded here."));
        }
        if (!keepingExistingAdmin && !allowedRoles.contains(request.role())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Admin accounts cannot be created or assigned through User Management."));
        }

        Date hireDate;
        BigDecimal salary;
        try {
            hireDate = parseHireDate(request.hireDate());
            salary = parseSalary(request.salary());
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
        }

        if (request.password() != null && !request.password().isBlank()
                && request.password().length() < 6) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Password must contain at least 6 characters."));
        }

        if (existing.employeeId() != null) {
            jdbcTemplate.update("""
                    UPDATE employees
                    SET first_name = ?, last_name = ?, phone = ?, email = ?,
                        job_title = ?, hire_date = ?, salary = ?
                    WHERE employee_id = ?
                    """,
                    request.firstName().trim(), request.lastName().trim(), request.phone(),
                    request.email(), request.jobTitle(), hireDate, salary, existing.employeeId());
        }

        if (request.password() != null && !request.password().isBlank()) {
            jdbcTemplate.update("""
                    UPDATE users SET username = ?, role = ?, password_hash = ? WHERE user_id = ?
                    """, request.username().trim(), request.role(),
                    passwordEncoder.encode(request.password()), userId);
        } else {
            jdbcTemplate.update("UPDATE users SET username = ?, role = ? WHERE user_id = ?",
                    request.username().trim(), request.role(), userId);
        }

        return ResponseEntity.ok(Map.of("message", "User account updated successfully."));
    }

    @PatchMapping("/{userId}/status")
    @Transactional
    public ResponseEntity<Map<String, String>> updateUserStatus(
            @PathVariable int userId, @RequestBody Map<String, String> request,
            Authentication authentication) {
        String status = "Active".equalsIgnoreCase(request.get("status")) ? "Active" : "Inactive";
        UserDeleteRow user;
        try {
            user = jdbcTemplate.queryForObject(
                    "SELECT username, role, employee_id FROM users WHERE user_id = ?",
                    (rs, rowNum) -> new UserDeleteRow(rs.getString("username"), rs.getString("role"), rs.getObject("employee_id", Integer.class)), userId);
        } catch (org.springframework.dao.EmptyResultDataAccessException exception) {
            return ResponseEntity.notFound().build();
        }
        if (authentication != null && user.username().equals(authentication.getName()) && "Inactive".equals(status)) {
            return ResponseEntity.badRequest().body(Map.of("message", "You cannot deactivate the account currently signed in."));
        }
        if ("Admin".equals(user.role()) && "Inactive".equals(status)) {
            Integer adminCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE role = 'Admin' AND account_status = 'Active'", Integer.class);
            if (adminCount != null && adminCount <= 1) return ResponseEntity.badRequest().body(Map.of("message", "At least one active Admin account must remain."));
        }
        jdbcTemplate.update("UPDATE users SET account_status = ? WHERE user_id = ?", status, userId);
        return ResponseEntity.ok(Map.of("message", "User account " + status.toLowerCase() + " successfully."));
    }

    // ==========================================
    // DELETE USER ACCOUNT (LEGACY ENDPOINT)
    // ==========================================

    @DeleteMapping("/{userId}")
    @Transactional
    public ResponseEntity<Map<String, String>> deleteUser(
            @PathVariable int userId, Authentication authentication) {

        UserDeleteRow user;
        try {
            user = jdbcTemplate.queryForObject(
                    "SELECT username, role, employee_id FROM users WHERE user_id = ?",
                    (rs, rowNum) -> new UserDeleteRow(
                            rs.getString("username"), rs.getString("role"),
                            rs.getObject("employee_id", Integer.class)), userId);
        } catch (org.springframework.dao.EmptyResultDataAccessException exception) {
            return ResponseEntity.notFound().build();
        }

        if (authentication != null && user.username().equals(authentication.getName())) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "You cannot delete the account currently signed in."));
        }

        if ("Admin".equals(user.role())) {
            Integer adminCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM users WHERE role = 'Admin' AND account_status = 'Active'",
                    Integer.class);
            if (adminCount != null && adminCount <= 1) {
                return ResponseEntity.badRequest().body(
                        Map.of("message", "At least one active Admin account must remain."));
            }
        }

        jdbcTemplate.update("DELETE FROM users WHERE user_id = ?", userId);
        if (user.employeeId() != null) {
            jdbcTemplate.update("DELETE FROM employees WHERE employee_id = ?", user.employeeId());
        }
        return ResponseEntity.ok(Map.of("message", "User account deleted successfully."));
    }

    private Date parseHireDate(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return Date.valueOf(LocalDate.parse(value));
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Enter a valid hire date and non-negative salary.");
        }
    }

    private BigDecimal parseSalary(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            BigDecimal parsed = new BigDecimal(value);
            if (parsed.signum() < 0) throw new NumberFormatException();
            return parsed;
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Enter a valid hire date and non-negative salary.");
        }
    }

    private record UserRow(Integer employeeId, String username, String role) {}

    private record UserDeleteRow(String username, String role, Integer employeeId) {}

    // ==========================================
    // REGISTRATION REQUEST
    // ==========================================

    public record RegisterUserRequest(
            String firstName,
            String lastName,
            String phone,
            String email,
            String jobTitle,
            String hireDate,
            String salary,
            String username,
            String password,
            String role
    ) {
    }

    public record UpdateUserRequest(
            String firstName,
            String lastName,
            String phone,
            String email,
            String jobTitle,
            String hireDate,
            String salary,
            String username,
            String password,
            String role
    ) {
    }
}
