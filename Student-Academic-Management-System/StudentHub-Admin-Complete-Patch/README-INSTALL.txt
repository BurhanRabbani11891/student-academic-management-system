STUDENTHUB ADMIN MODULE PATCH

Target project: Student-Academic-Management-System (Spring Boot 4.x, Java 21)
Database: existing student_academic_db (MariaDB)

IMPORTANT
- Back up your project folder first.
- Do NOT import schema.sql or drop/recreate database tables.
- This patch assumes the live column names from the supplied CSV export:
  students.student_id, registration_no, program_name, batch_year, etc.
  users.user_id, password_hash, role, enabled.
- Student DELETE is intentionally a soft delete (sets enrollment_status=INACTIVE) to preserve academic history.
- This is an administrator-focused first integration patch. Course creation/deactivation, enrolments, attendance, assessment creation/mark entry, fee entry, grading-band entry, reports and user account creation/status are included. Result listing is read-only; automatic final result/GPA calculation and student self-service login linkage need a follow-up integration pass against the official grading policy.

INSTALL
Copy the contents of this patch into the matching paths in your existing project, allowing overwrite:
1. src/main/java/com/sms/student_management_system/controller/
2. src/main/java/com/sms/student_management_system/config/SecurityConfig.java
3. src/main/resources/static/index.html, script.js, style.css

Then from the project root run:
  .\mvnw.cmd clean test
  .\mvnw.cmd spring-boot:run
Open http://localhost:8080 and sign in using your existing ADMIN account.

If your existing Spring Security login password is valid BCrypt, it remains unchanged. This patch does not modify users or any database records.
