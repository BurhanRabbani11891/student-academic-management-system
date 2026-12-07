package com.sms.student_management_system.controller;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final JdbcTemplate jdbc;
    public StudentController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private static final String SELECT = """
        SELECT s.student_id AS studentId, s.registration_no AS registrationNo,
               s.first_name AS firstName, s.last_name AS lastName,
               s.father_name AS fatherName, s.phone, s.email,
               s.program_name AS programName, s.batch_year AS batchYear,
               s.current_semester AS currentSemester,
               s.enrollment_status AS enrollmentStatus,
               COALESCE((SELECT sr.cgpa FROM semester_results sr
                         WHERE sr.student_id=s.student_id
                         ORDER BY sr.semester_id DESC LIMIT 1), 0.00) AS cgpa
        FROM students s
        """;

    @GetMapping
    public List<Map<String,Object>> all(@RequestParam(required=false) String q) {
        String sql = SELECT + (q == null || q.isBlank() ? " ORDER BY s.student_id DESC" :
            " WHERE s.registration_no LIKE ? OR s.first_name LIKE ? OR s.last_name LIKE ? OR s.father_name LIKE ? ORDER BY s.student_id DESC");
        if (q == null || q.isBlank()) return jdbc.queryForList(sql);
        String term = "%" + q.trim() + "%";
        return jdbc.queryForList(sql, term, term, term, term);
    }

    @GetMapping("/stats")
    public Map<String,Object> stats() {
        return jdbc.queryForMap("""
            SELECT COUNT(*) totalStudents,
                   SUM(enrollment_status='ACTIVE') activeStudents,
                   ROUND(COALESCE(AVG(NULLIF((SELECT sr.cgpa FROM semester_results sr WHERE sr.student_id=s.student_id ORDER BY sr.semester_id DESC LIMIT 1),0)),0),2) averageGpa
            FROM students s
            """);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> create(@RequestBody Map<String,Object> body) {
        String reg = required(body,"registrationNo");
        String first = required(body,"firstName");
        String father = required(body,"fatherName");
        String program = required(body,"programName");
        Integer batch = number(body.get("batchYear"), 2024);
        Integer semester = number(body.get("currentSemester"), 1);
        validateSemester(semester);
        jdbc.update("""
            INSERT INTO students (registration_no,first_name,last_name,father_name,date_of_birth,gender,phone,email,address,emergency_contact,program_name,batch_year,admission_date,current_semester,enrollment_status)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
            """, reg, first, value(body,"lastName"), father, value(body,"dateOfBirth"), value(body,"gender"), value(body,"phone"), value(body,"email"), value(body,"address"), value(body,"emergencyContact"), program, batch, value(body,"admissionDate"), semester, "ACTIVE");
        return Map.of("message","Student created","registrationNo",reg);
    }

    @PutMapping("/{id}")
    public Map<String,Object> update(@PathVariable long id, @RequestBody Map<String,Object> body) {
        String reg = required(body,"registrationNo");
        String first = required(body,"firstName");
        String father = required(body,"fatherName");
        String program = required(body,"programName");
        Integer semester = number(body.get("currentSemester"),1); validateSemester(semester);
        int changed = jdbc.update("""
            UPDATE students SET registration_no=?,first_name=?,last_name=?,father_name=?,date_of_birth=?,gender=?,phone=?,email=?,address=?,emergency_contact=?,program_name=?,batch_year=?,admission_date=?,current_semester=?,enrollment_status=?
            WHERE student_id=?
            """, reg, first, value(body,"lastName"), father, value(body,"dateOfBirth"), value(body,"gender"), value(body,"phone"), value(body,"email"), value(body,"address"), value(body,"emergencyContact"), program, number(body.get("batchYear"),2024), value(body,"admissionDate"), semester, valueOr(body,"enrollmentStatus","ACTIVE"), id);
        if (changed == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Student not found");
        return Map.of("message","Student updated");
    }

    @DeleteMapping("/{id}")
    public Map<String,Object> delete(@PathVariable long id) {
        int changed = jdbc.update("DELETE FROM students WHERE student_id=?", id);
        if (changed == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Student not found");
        return Map.of("message","Student deleted");
    }

    private String required(Map<String,Object> b,String k) { String v=value(b,k); if(v==null || v.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,k+" is required"); return v.trim(); }
    private String value(Map<String,Object> b,String k) { Object v=b.get(k); return v==null || v.toString().isBlank()?null:v.toString().trim(); }
    private String valueOr(Map<String,Object> b,String k,String d) { String v=value(b,k); return v==null?d:v; }
    private Integer number(Object v,int d) { try{return v==null?d:Integer.valueOf(v.toString());}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid number");} }
    private void validateSemester(int n) { if(n<1 || n>8) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Semester must be 1 to 8"); }
}
