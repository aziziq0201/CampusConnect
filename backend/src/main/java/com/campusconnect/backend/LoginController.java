package com.campusconnect.backend;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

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
    public ResponseEntity<String> login(@RequestBody Credentials c, HttpServletRequest request) {
        if (c.email() == null || c.password() == null || c.password().length() > 64) {
            return ResponseEntity.badRequest().body("Invalid details");
        }
        var rows = jdbc.queryForList(
                "SELECT id, password_hash, role FROM users WHERE email = ?", c.email());
        if (rows.isEmpty() || !encoder.matches(c.password(), (String) rows.get(0).get("password_hash"))) {
            return ResponseEntity.status(401).body("Wrong email or password");
        }
        request.getSession();
        request.changeSessionId(); // new ID after login, for safety
        request.getSession().setAttribute("userId", rows.get(0).get("id"));
        return ResponseEntity.ok((String) rows.get(0).get("role"));
    }

    @GetMapping("/me")
    public ResponseEntity<String> me(HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body("Please log in");
        }
        return ResponseEntity.ok("Logged in as user " + userId);
    }
    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok("Logged out");
    }
}