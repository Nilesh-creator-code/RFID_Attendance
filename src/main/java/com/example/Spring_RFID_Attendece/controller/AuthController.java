package com.example.Spring_RFID_Attendece.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Redirect after login based on role
    @GetMapping("/post-login")
    public String postLogin(Authentication authentication) {
        boolean isTeacher = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .anyMatch(a -> a.equals("ROLE_TEACHER"));
        return isTeacher ? "redirect:/teacher/home" : "redirect:/student/home";
    }

    @GetMapping("/teacher/home")
    public String teacherDashboard(Model model) {
        return "teacher-dashboard";
    }

    @GetMapping("/student/home")
    public String studentDashboard(Model model) {
        return "student-dashboard";
    }
}


