
package com.sms.student_management_system.repository;

import com.sms.student_management_system.model.Student;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class StudentRepository {

    private final JdbcTemplate jdbcTemplate;

    public StudentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Student> findAll() {
        String sql = "SELECT Student_ID, first_name, last_name, major, Phone, GPA, DOB FROM sdata";

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Student(
                        rs.getString("Student_ID"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("major"),
                        rs.getString("Phone"),
                        rs.getString("GPA"),
                        rs.getString("DOB")
                )
        );
    }

    public Optional<Student> findById(String id) {
        String sql = "SELECT Student_ID, first_name, last_name, major, Phone, GPA, DOB FROM sdata WHERE Student_ID = ?";

        List<Student> students = jdbcTemplate.query(sql,
                (rs, rowNum) -> new Student(
                        rs.getString("Student_ID"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("major"),
                        rs.getString("Phone"),
                        rs.getString("GPA"),
                        rs.getString("DOB")
                ), id);

        return students.stream().findFirst();
    }

    public int save(Student student) {
        String sql = "INSERT INTO sdata (Student_ID, first_name, last_name, major, Phone, GPA, DOB) VALUES (?, ?, ?, ?, ?, ?, ?)";

        return jdbcTemplate.update(sql,
                student.studentId(),
                student.firstName(),
                student.lastName(),
                student.major(),
                student.phone(),
                student.gpa(),
                student.dob());
    }

    public int update(String id, Student student) {
        String sql = "UPDATE sdata SET first_name=?, last_name=?, major=?, Phone=?, GPA=?, DOB=? WHERE Student_ID=?";

        return jdbcTemplate.update(sql,
                student.firstName(),
                student.lastName(),
                student.major(),
                student.phone(),
                student.gpa(),
                student.dob(),
                id);
    }

    public int delete(String id) {
        String sql = "DELETE FROM sdata WHERE Student_ID=?";
        return jdbcTemplate.update(sql, id);
    }
}
