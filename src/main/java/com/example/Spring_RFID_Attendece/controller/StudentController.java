package com.example.Spring_RFID_Attendece.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.Spring_RFID_Attendece.entity.Student;
import com.example.Spring_RFID_Attendece.service.AttendanceService;
import com.example.Spring_RFID_Attendece.service.StudentService;

@Controller
public class StudentController {

    private final StudentService studentService;
    private final AttendanceService attendanceService;

    // ✅ Constructor injection instead of field injection
    public StudentController(StudentService studentService, AttendanceService attendanceService) {
        this.studentService = studentService;
        this.attendanceService = attendanceService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Student> students = studentService.getAllStudents();
        int totalStudents = students.size();

        double avgAttendance = 0.0;
        Map<Long, Double> attendancePercentages = new HashMap<>();
        Map<Long, String> attendanceStatuses = new HashMap<>();

        if (!students.isEmpty()) {
            double sum = 0.0;
            for (Student s : students) {
                double percentage = attendanceService.getAttendancePercentage(s.getId());
                attendancePercentages.put(s.getId(), percentage);

                // ✅ Provide a status instead of hardcoded CSS class
                String status = percentage >= 75 ? "GOOD" : percentage >= 60 ? "MEDIUM" : "LOW";
                attendanceStatuses.put(s.getId(), status);

                sum += percentage;
            }
            avgAttendance = sum / students.size();
        }

        model.addAttribute("students", students);
        model.addAttribute("attendancePercentages", attendancePercentages);
        model.addAttribute("attendanceStatuses", attendanceStatuses);
        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("avgAttendance", avgAttendance);

        return "index"; // Thymeleaf template name
    }

    @GetMapping("/students")
    public String getStudents(Model model) {
        List<Student> students = studentService.getAllStudents();
        model.addAttribute("students", students);
        return "students";
    }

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

    @GetMapping("/add-student")
    public String addStudentForm(Model model) {
        model.addAttribute("student", new Student());
        return "add-student";
    }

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
