package com.sms.student_management_system.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController {
    private final JdbcTemplate db;
    public AdminApiController(JdbcTemplate db) { this.db=db; }

    @GetMapping("/csrf") public Map<String,String> csrf(HttpServletRequest request) {
        CsrfToken token=(CsrfToken)request.getAttribute(CsrfToken.class.getName());
        return token==null?Map.of():Map.of("token",token.getToken(),"headerName",token.getHeaderName());
    }
    @GetMapping("/dashboard") public Map<String,Object> dashboard() {
        Map<String,Object> m=new LinkedHashMap<>();
        m.put("totalStudents", scalar("SELECT COUNT(*) FROM students"));
        m.put("activeStudents", scalar("SELECT COUNT(*) FROM students WHERE enrollment_status='ACTIVE'"));
        m.put("courses", scalar("SELECT COUNT(*) FROM courses WHERE active=1"));
        m.put("feesOutstanding", scalar("SELECT COALESCE(SUM(amount_due-amount_paid),0) FROM fee_records"));
        m.put("recentStudents", db.queryForList("SELECT student_id,registration_no,first_name,last_name,program_name,batch_year,enrollment_status FROM students ORDER BY student_id DESC LIMIT 8"));
        return m;
    }
    @GetMapping("/semesters") public List<Map<String,Object>> semesters(){ return db.queryForList("SELECT semester_id,semester_number,semester_name,academic_year FROM semesters ORDER BY semester_number"); }
    @GetMapping("/courses") public List<Map<String,Object>> courses(){ return db.queryForList("SELECT c.course_id,c.course_code,c.course_title,c.semester_id,s.semester_number,c.theory_credit_hours,c.lab_credit_hours,c.course_type,c.active FROM courses c JOIN semesters s ON s.semester_id=c.semester_id ORDER BY s.semester_number,c.course_code"); }
    @PostMapping("/courses") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> addCourse(@RequestBody Map<String,Object> c){
        db.update("INSERT INTO courses(course_code,course_title,semester_id,prerequisite_course_id,theory_credit_hours,lab_credit_hours,course_type,active) VALUES(?,?,?,?,?,?,?,?)", req(c,"course_code"),req(c,"course_title"),req(c,"semester_id"),c.get("prerequisite_course_id"),c.getOrDefault("theory_credit_hours",0),c.getOrDefault("lab_credit_hours",0),c.getOrDefault("course_type","CORE"),c.getOrDefault("active",true)); return Map.of("message","Course added"); }
    @PutMapping("/courses/{id}") public Map<String,Object> updateCourse(@PathVariable long id,@RequestBody Map<String,Object> c){ db.update("UPDATE courses SET course_code=?,course_title=?,semester_id=?,prerequisite_course_id=?,theory_credit_hours=?,lab_credit_hours=?,course_type=?,active=? WHERE course_id=?",req(c,"course_code"),req(c,"course_title"),req(c,"semester_id"),c.get("prerequisite_course_id"),c.getOrDefault("theory_credit_hours",0),c.getOrDefault("lab_credit_hours",0),c.getOrDefault("course_type","CORE"),c.getOrDefault("active",true),id); return Map.of("message","Course updated"); }
    @DeleteMapping("/courses/{id}") public Map<String,Object> deactivateCourse(@PathVariable long id){ db.update("UPDATE courses SET active=0 WHERE course_id=?",id); return Map.of("message","Course deactivated"); }

    @GetMapping("/attendance") public List<Map<String,Object>> attendance(){ return db.queryForList("SELECT a.attendance_id,a.class_date,a.attendance_status,a.remarks,st.registration_no,st.first_name,st.last_name,c.course_code,c.course_title FROM attendance a JOIN student_courses sc ON sc.student_course_id=a.student_course_id JOIN students st ON st.student_id=sc.student_id JOIN courses c ON c.course_id=sc.course_id ORDER BY a.class_date DESC LIMIT 300"); }
    @PostMapping("/attendance") public Map<String,Object> markAttendance(@RequestBody Map<String,Object> a){ db.update("INSERT INTO attendance(student_course_id,class_date,attendance_status,remarks) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE attendance_status=VALUES(attendance_status),remarks=VALUES(remarks)",req(a,"student_course_id"),req(a,"class_date"),req(a,"attendance_status"),a.get("remarks")); return Map.of("message","Attendance saved"); }
    @GetMapping("/enrollments") public List<Map<String,Object>> enrollments(){ return db.queryForList("SELECT sc.student_course_id,sc.student_id,sc.course_id,sc.academic_year,sc.enrollment_status,st.registration_no,st.first_name,st.last_name,c.course_code,c.course_title,s.semester_number FROM student_courses sc JOIN students st ON st.student_id=sc.student_id JOIN courses c ON c.course_id=sc.course_id JOIN semesters s ON s.semester_id=c.semester_id ORDER BY sc.student_course_id DESC"); }
    @PostMapping("/enrollments") public Map<String,Object> enroll(@RequestBody Map<String,Object> e){ db.update("INSERT INTO student_courses(student_id,course_id,academic_year,enrollment_status) VALUES(?,?,?,?)",req(e,"student_id"),req(e,"course_id"),req(e,"academic_year"),e.getOrDefault("enrollment_status","ENROLLED")); return Map.of("message","Student enrolled in course"); }

    @GetMapping("/assessments") public List<Map<String,Object>> assessments(){ return db.queryForList("SELECT a.assessment_id,a.course_id,a.assessment_name,a.assessment_type,a.total_marks,a.weight_percentage,a.assessment_date,c.course_code,c.course_title FROM assessments a JOIN courses c ON c.course_id=a.course_id ORDER BY a.assessment_date DESC"); }
    @PostMapping("/assessments") public Map<String,Object> addAssessment(@RequestBody Map<String,Object> a){ db.update("INSERT INTO assessments(course_id,assessment_name,assessment_type,total_marks,weight_percentage,assessment_date) VALUES(?,?,?,?,?,?)",req(a,"course_id"),req(a,"assessment_name"),req(a,"assessment_type"),req(a,"total_marks"),req(a,"weight_percentage"),a.get("assessment_date")); return Map.of("message","Assessment created"); }
    @PostMapping("/marks") public Map<String,Object> saveMark(@RequestBody Map<String,Object> m){ db.update("INSERT INTO assessment_marks(assessment_id,student_id,obtained_marks) VALUES(?,?,?) ON DUPLICATE KEY UPDATE obtained_marks=VALUES(obtained_marks)",req(m,"assessment_id"),req(m,"student_id"),req(m,"obtained_marks")); return Map.of("message","Mark saved"); }
    @GetMapping("/fees") public List<Map<String,Object>> fees(){ return db.queryForList("SELECT f.fee_id,f.student_id,f.semester_id,f.fee_type,f.description,f.amount_due,f.amount_paid,f.due_date,f.payment_date,f.payment_method,f.receipt_number,f.payment_status,s.registration_no,s.first_name,s.last_name FROM fee_records f JOIN students s ON s.student_id=f.student_id ORDER BY f.fee_id DESC"); }
    @PostMapping("/fees") public Map<String,Object> addFee(@RequestBody Map<String,Object> f){ db.update("INSERT INTO fee_records(student_id,semester_id,fee_type,description,amount_due,amount_paid,due_date,payment_date,payment_method,receipt_number,payment_status) VALUES(?,?,?,?,?,?,?,?,?,?,?)",req(f,"student_id"),req(f,"semester_id"),req(f,"fee_type"),f.get("description"),req(f,"amount_due"),f.getOrDefault("amount_paid",0),f.get("due_date"),f.get("payment_date"),f.get("payment_method"),f.get("receipt_number"),f.getOrDefault("payment_status","UNPAID")); return Map.of("message","Fee record saved"); }
    @GetMapping("/grading-scale") public List<Map<String,Object>> grades(){ return db.queryForList("SELECT grade_id,letter_grade,minimum_percentage,maximum_percentage,grade_point,description FROM grading_scale ORDER BY minimum_percentage DESC"); }
    @PostMapping("/grading-scale") public Map<String,Object> addGrade(@RequestBody Map<String,Object> g){ db.update("INSERT INTO grading_scale(letter_grade,minimum_percentage,maximum_percentage,grade_point,description) VALUES(?,?,?,?,?)",req(g,"letter_grade"),req(g,"minimum_percentage"),req(g,"maximum_percentage"),req(g,"grade_point"),g.get("description")); return Map.of("message","Grade scale saved"); }
    @GetMapping("/results") public List<Map<String,Object>> results(){ return db.queryForList("SELECT cr.result_id,cr.total_percentage,cr.grade_points,cr.quality_points,cr.result_status,st.registration_no,st.first_name,st.last_name,c.course_code,c.course_title,s.semester_number FROM course_results cr JOIN student_courses sc ON sc.student_course_id=cr.student_course_id JOIN students st ON st.student_id=sc.student_id JOIN courses c ON c.course_id=sc.course_id JOIN semesters s ON s.semester_id=c.semester_id ORDER BY st.registration_no,s.semester_number"); }
    @GetMapping("/reports") public Map<String,Object> reports(){ return Map.of("studentsByBatch",db.queryForList("SELECT batch_year,COUNT(*) total FROM students GROUP BY batch_year ORDER BY batch_year DESC"),"feeSummary",db.queryForList("SELECT payment_status,COUNT(*) records,SUM(amount_due) due,SUM(amount_paid) paid FROM fee_records GROUP BY payment_status"),"attendanceSummary",db.queryForList("SELECT attendance_status,COUNT(*) total FROM attendance GROUP BY attendance_status")); }
    private Object scalar(String sql){ return db.queryForObject(sql,Object.class); }
    private Object req(Map<String,Object> m,String k){ Object v=m.get(k); if(v==null || v.toString().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,k+" is required"); return v; }
}
