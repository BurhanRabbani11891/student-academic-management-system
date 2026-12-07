package com.sms.student_management_system.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final JdbcTemplate jdbc;
    public StudentController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping
    public List<Map<String, Object>> getAllStudents() {
        return jdbc.queryForList("SELECT id, registration_no, first_name, last_name, program, batch, current_semester, enrollment_status FROM students ORDER BY registration_no");
    }
}
