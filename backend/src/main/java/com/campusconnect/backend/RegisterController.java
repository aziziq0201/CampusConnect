package com.campusconnect.backend;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
public class RegisterController {
    private final JdbcTemplate jdbc;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public RegisterController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    record Student(String name, String email, String password) {}

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody Student s) {
        if (s.name() == null || s.email() == null || s.password() == null
                || s.password().length() < 8 || s.password().length() > 64) {
            return ResponseEntity.badRequest().body("Invalid details");
        }
        try {
            jdbc.update("INSERT INTO users (name, email, password_hash) VALUES (?, ?, ?)",
                    s.name(), s.email(), encoder.encode(s.password()));
            return ResponseEntity.status(201).body("Registered");
        } catch (DuplicateKeyException e) {
            return ResponseEntity.status(409).body("Email already registered");
        }
    }
}