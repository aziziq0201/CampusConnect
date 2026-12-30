package com.campusconnect.backend;

import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
public class ApplicationController {
    private final JdbcTemplate jdbc;

    public ApplicationController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostMapping("/opportunities/{id}/apply")
    public ResponseEntity<String> apply(@PathVariable int id, HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body("Please log in");
        }
        String role = jdbc.queryForObject(
                "SELECT role FROM users WHERE id = ?", String.class, userId);
        if (!"student".equals(role)) {
            return ResponseEntity.status(403).body("Students only");
        }
        try {
            int rows = jdbc.update(
                    "INSERT INTO applications (user_id, opportunity_id) "
                    + "SELECT ?, id FROM opportunities WHERE id = ? AND last_date >= CURRENT_DATE",
                    userId, id);
            if (rows == 0) {
                return ResponseEntity.status(404).body("Opening not found or closed");
            }
            return ResponseEntity.status(201).body("Applied");
        } catch (DuplicateKeyException e) {
            return ResponseEntity.status(409).body("Already applied");
        }
    }
    @GetMapping("/my-applications")
    public ResponseEntity<?> mine(HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body("Please log in");
        }
        return ResponseEntity.ok(jdbc.queryForList(
                "SELECT a.id, o.title, o.company, a.status, "
                + "DATE_FORMAT(a.applied_on, '%Y-%m-%d') AS applied_on "
                + "FROM applications a JOIN opportunities o ON o.id = a.opportunity_id "
                + "WHERE a.user_id = ?",
                userId));
    }
}