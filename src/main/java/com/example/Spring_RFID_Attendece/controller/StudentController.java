package com.example.Spring_RFID_Attendece.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.Spring_RFID_Attendece.entity.Student;
import com.example.Spring_RFID_Attendece.service.AttendanceService;
import com.example.Spring_RFID_Attendece.service.NotificationService;
import com.example.Spring_RFID_Attendece.service.StudentService;

@Controller
public class StudentController {

    private final StudentService studentService;
    private final AttendanceService attendanceService;
    private final NotificationService notificationService;

    // ✅ Constructor injection instead of field injection
    public StudentController(StudentService studentService, AttendanceService attendanceService, NotificationService notificationService) {
        this.studentService = studentService;
        this.attendanceService = attendanceService;
        this.notificationService = notificationService;
    }

    @GetMapping("/")
    public String home(Model model) {
        // Check if user is authenticated
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && !(authentication instanceof AnonymousAuthenticationToken)) {
            boolean isTeacher = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"));
            return "redirect:" + (isTeacher ? "/teacher/home" : "/student/home");
        }

        // If not authenticated, redirect to login (handled by SecurityConfig)
        return "redirect:/login";
    }

    @PreAuthorize("hasRole('TEACHER')")
    @GetMapping("/students")
    public String getStudents(Model model) {
        List<Student> students = studentService.getAllStudents();
        model.addAttribute("students", students);
        return "students";
    }

    @PreAuthorize("hasRole('TEACHER')")
    @GetMapping("/attendance/{id}")
    public String getAttendance(@PathVariable Long id, Model model) {
        // ✅ Throw exception if student not found
        Student student = studentService.getStudentById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));

        var attendance = attendanceService.getAttendanceByStudentId(id);
        double percentage = attendanceService.getAttendancePercentage(id);

        model.addAttribute("attendance", attendance);
        model.addAttribute("percentage", percentage);
        model.addAttribute("student", student);

        return "attendance";
    }

    @PreAuthorize("hasRole('TEACHER')")
    @GetMapping("/add-student")
    public String addStudentForm(Model model) {
        model.addAttribute("student", new Student());
        return "add-student";
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PostMapping("/add-student")
    public String addStudent(@ModelAttribute Student student) {
        studentService.saveStudent(student);
        return "redirect:/students";
    }

    @GetMapping("/report")
    public String report(Model model) {
        List<Student> students = studentService.getAllStudents();
        model.addAttribute("students", students);
        model.addAttribute("attendanceService", attendanceService);
        return "report";
    }
}
