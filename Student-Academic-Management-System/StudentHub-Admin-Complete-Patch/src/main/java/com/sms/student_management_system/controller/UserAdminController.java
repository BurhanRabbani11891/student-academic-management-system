package com.sms.student_management_system.controller;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController @RequestMapping("/api/admin/users")
public class UserAdminController {
 private final JdbcTemplate db; private final PasswordEncoder encoder;
 public UserAdminController(JdbcTemplate db, PasswordEncoder encoder){this.db=db;this.encoder=encoder;}
 @GetMapping public List<Map<String,Object>> all(){return db.queryForList("SELECT user_id,username,role,enabled,created_at FROM users ORDER BY user_id DESC");}
 @PostMapping public Map<String,Object> create(@RequestBody Map<String,Object> u){String username=req(u,"username");String password=req(u,"password");String role=String.valueOf(u.getOrDefault("role","STUDENT")).toUpperCase();if(!role.equals("ADMIN")&&!role.equals("STUDENT"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid role");db.update("INSERT INTO users(username,password_hash,role,enabled) VALUES(?,?,?,1)",username,encoder.encode(password),role);return Map.of("message","User account created");}
 @PatchMapping("/{id}/enabled") public Map<String,Object> enabled(@PathVariable long id,@RequestBody Map<String,Object> b){db.update("UPDATE users SET enabled=? WHERE user_id=?",Boolean.parseBoolean(String.valueOf(b.get("enabled"))),id);return Map.of("message","Account status updated");}
 private String req(Map<String,Object> m,String k){Object v=m.get(k);if(v==null||v.toString().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,k+" is required");return v.toString();}
}
