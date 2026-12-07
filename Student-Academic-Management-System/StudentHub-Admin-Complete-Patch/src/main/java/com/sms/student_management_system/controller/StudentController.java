package com.sms.student_management_system.controller;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final JdbcTemplate jdbc;
    public StudentController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping
    public List<Map<String,Object>> getAllStudents(@RequestParam(required=false) String search) {
        String sql = "SELECT student_id AS id, registration_no, first_name, last_name, father_name, phone, email, program_name AS program, batch_year, current_semester, enrollment_status, date_of_birth, gender, address FROM students " +
                (search == null || search.isBlank() ? "" : "WHERE registration_no LIKE ? OR first_name LIKE ? OR last_name LIKE ? OR phone LIKE ? ") +
                "ORDER BY registration_no";
        if (search == null || search.isBlank()) return jdbc.queryForList(sql);
        String q = "%" + search.trim() + "%";
        return jdbc.queryForList(sql, q, q, q, q);
    }

    @GetMapping("/{id}")
    public Map<String,Object> getStudent(@PathVariable long id) {
        return jdbc.query("SELECT * FROM students WHERE student_id=?", rs -> {
            if (!rs.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
            Map<String,Object> m = new LinkedHashMap<>();
            var md = rs.getMetaData(); for (int i=1;i<=md.getColumnCount();i++) m.put(md.getColumnLabel(i), rs.getObject(i));
            return m;
        }, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> create(@RequestBody Map<String,Object> s) {
        required(s, "registration_no"); required(s, "first_name"); required(s, "father_name");
        String sql = "INSERT INTO students (registration_no, first_name, last_name, father_name, date_of_birth, gender, phone, email, address, emergency_contact, program_name, batch_year, admission_date, current_semester, enrollment_status) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        jdbc.update(sql, val(s,"registration_no"), val(s,"first_name"), val(s,"last_name"), val(s,"father_name"), val(s,"date_of_birth"), val(s,"gender"), val(s,"phone"), val(s,"email"), val(s,"address"), val(s,"emergency_contact"), val(s,"program_name","BS Software Engineering"), val(s,"batch_year"), val(s,"admission_date"), val(s,"current_semester",1), val(s,"enrollment_status","ACTIVE"));
        return Map.of("message","Student added successfully", "studentId", jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class));
    }

    @PutMapping("/{id}")
    public Map<String,Object> update(@PathVariable long id, @RequestBody Map<String,Object> s) {
        int n = jdbc.update("UPDATE students SET registration_no=?, first_name=?, last_name=?, father_name=?, date_of_birth=?, gender=?, phone=?, email=?, address=?, emergency_contact=?, program_name=?, batch_year=?, admission_date=?, current_semester=?, enrollment_status=? WHERE student_id=?",
            val(s,"registration_no"), val(s,"first_name"), val(s,"last_name"), val(s,"father_name"), val(s,"date_of_birth"), val(s,"gender"), val(s,"phone"), val(s,"email"), val(s,"address"), val(s,"emergency_contact"), val(s,"program_name","BS Software Engineering"), val(s,"batch_year"), val(s,"admission_date"), val(s,"current_semester",1), val(s,"enrollment_status","ACTIVE"), id);
        if (n == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        return Map.of("message","Student updated successfully");
    }

    // Safe delete: retain academic history and mark the student inactive.
    @DeleteMapping("/{id}")
    public Map<String,Object> delete(@PathVariable long id) {
        int n = jdbc.update("UPDATE students SET enrollment_status='INACTIVE' WHERE student_id=?", id);
        if (n == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        return Map.of("message","Student marked inactive. Academic history was preserved.");
    }

    private static Object val(Map<String,Object> m, String k) { return m.get(k); }
    private static Object val(Map<String,Object> m, String k, Object d) { return m.getOrDefault(k,d); }
    private static void required(Map<String,Object> m, String k) { if (m.get(k)==null || m.get(k).toString().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, k + " is required"); }
}
