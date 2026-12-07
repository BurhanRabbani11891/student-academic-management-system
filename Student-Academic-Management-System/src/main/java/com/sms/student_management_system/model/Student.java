package com.sms.student_management_system.model;

public record Student(
        String studentId,
        String firstName,
        String lastName,
        String major,
        String phone,
        String gpa,
        String dob
) {
}