package com.example.Spring_RFID_Attendece.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.Spring_RFID_Attendece.entity.Student;
import com.example.Spring_RFID_Attendece.repository.StudentRepository;

@Controller
public class StudentProfileController {

    private final StudentRepository studentRepository;

    public StudentProfileController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @GetMapping("/student/profile")
    public String profile(Authentication auth, Model model) {
        String username = auth.getName();
        Student student = studentRepository.findByEmail(username)
                .or(() -> studentRepository.findByRollNumber(username))
                .orElseThrow();
        model.addAttribute("student", student);
        return "student-profile";
    }

    @PostMapping("/student/profile")
    public String update(Authentication auth,
                         @RequestParam String name,
                         @RequestParam String email) {
        String username = auth.getName();
        Student student = studentRepository.findByEmail(username)
                .or(() -> studentRepository.findByRollNumber(username))
                .orElseThrow();
        student.setName(name);
        student.setEmail(email);
        // Do NOT allow changing RFID or role here
        studentRepository.save(student);
        return "redirect:/student/profile";
    }
}


