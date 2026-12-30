package com.campusconnect.backend;

import java.time.LocalDate;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
public class OpportunityController {
    private final JdbcTemplate jdbc;

    public OpportunityController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    record Opening(String title, String company, String description,
                   String location, Integer stipend, LocalDate lastDate) {}

    @PostMapping("/opportunities")
    public ResponseEntity<String> create(@RequestBody Opening o, HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body("Please log in");
        }
        String role = jdbc.queryForObject(
                "SELECT role FROM users WHERE id = ?", String.class, userId);
        if (!"admin".equals(role)) {
            return ResponseEntity.status(403).body("Admins only");
        }
        if (o.title() == null || o.company() == null || o.lastDate() == null) {
            return ResponseEntity.badRequest().body("Title, company and last date are required");
        }
        jdbc.update("INSERT INTO opportunities (title, company, description, location, stipend, last_date, posted_by) VALUES (?, ?, ?, ?, ?, ?, ?)",
                o.title(), o.company(), o.description(), o.location(), o.stipend(), o.lastDate(), userId);
        return ResponseEntity.status(201).body("Opening posted");
    }
    @GetMapping("/opportunities")
    public ResponseEntity<?> list(@RequestParam(defaultValue = "") String q, HttpSession session) {
        if (session.getAttribute("userId") == null) {
            return ResponseEntity.status(401).body("Please log in");
        }
        String like = "%" + q + "%";
        return ResponseEntity.ok(jdbc.queryForList(
                "SELECT id, title, company, location, stipend, DATE_FORMAT(last_date, '%Y-%m-%d') AS last_date FROM opportunities "
                + "WHERE last_date >= CURRENT_DATE AND (title LIKE ? OR company LIKE ? OR location LIKE ?) "
                + "ORDER BY last_date",
                like, like, like));
    }
}