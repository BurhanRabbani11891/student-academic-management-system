STUDENTHUB PATCH — INSTALLATION

IMPORTANT: Your live phpMyAdmin schema is different from schema.sql inside the old ZIP.
This patch targets the live names shown in your screenshots: students.student_id,
registration_no, program_name, batch_year; student_courses.student_course_id;
semester_results.sgpa/cgpa; users.user_id. Do NOT import the old schema.sql over your live DB.

1) Stop Spring Boot (Ctrl+C).
2) BACK UP your project folder and export student_academic_db from phpMyAdmin.
3) Copy the supplied files into the matching paths in your project, overwriting only:
   src/main/java/com/sms/student_management_system/controller/StudentController.java
   src/main/resources/static/index.html
   src/main/resources/static/script.js
   src/main/resources/static/style.css
   src/main/java/com/sms/student_management_system/config/SecurityConfig.java
4) Keep application.properties, schema.sql, users table, and your existing database unchanged.
5) Run: .\mvnw.cmd clean spring-boot:run
6) Open http://localhost:8080 and hard-refresh with Ctrl+F5.
7) If the table loads, the student GET API is connected. The included SecurityConfig temporarily ignores CSRF for /api/** for LOCAL TESTING only,
   so student add/edit/delete work while you evaluate the app. Do not deploy this CSRF setting
   publicly; production must use CSRF tokens.

OPTIONAL DEMO DATA:
Import sql/demo_students.sql in phpMyAdmin after selecting student_academic_db.
It inserts 1,000 DEMO-#### student rows only, does not delete existing data, and does not
create fake GPA values. Existing rows are retained. If you only want 5 sample records,
do not run this 1,000-row script.

GPA/CGPA:
The live students table has no GPA column. Dashboard CGPA is read from semester_results.cgpa.
Values are displayed clamped to 0.00–4.00. The API does not invent grades or overwrite results.

NOTE:
This patch implements the student directory, add/edit/delete interface, search, and dashboard
summary. It does not yet implement complete course, attendance, result-entry, or fee workflows.
