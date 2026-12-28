package com.campusconnect.backend;

import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
public class LoginController {
    private final JdbcTemplate jdbc;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public LoginController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    record Credentials(String email, String password) {}

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody Credentials c) {
        if (c.email() == null || c.password() == null || c.password().length() > 64) {
            return ResponseEntity.badRequest().body("Invalid details");
        }
        var hashes = jdbc.queryForList(
                "SELECT password_hash FROM users WHERE email = ?", String.class, c.email());
        if (hashes.isEmpty() || !encoder.matches(c.password(), hashes.get(0))) {
            return ResponseEntity.status(401).body("Wrong email or password");
        }
        return ResponseEntity.ok("Login successful");
    }
}