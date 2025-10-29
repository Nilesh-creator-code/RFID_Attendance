package com.example.Spring_RFID_Attendece.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.Spring_RFID_Attendece.entity.Attendance;
import com.example.Spring_RFID_Attendece.entity.Student;
import com.example.Spring_RFID_Attendece.service.AttendanceService;
import com.example.Spring_RFID_Attendece.service.StudentService;

@Controller
public class AttendanceViewController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private AttendanceService attendanceService;

    @GetMapping("/attendance-summary")
    public String getAttendanceSummary(@RequestParam("rfid") String rfid, Model model) {
        var studentOpt = studentService.getStudentByRfid(rfid);
        if (studentOpt.isEmpty()) {
            model.addAttribute("errorMessage", "Student not found with RFID: " + rfid);
            return "attendance-summary";
        }
        Student student = studentOpt.get();
        Long studentId = student.getId();

        // Total lectures attended (present count)
        long totalLecturesAttended = attendanceService.getAttendanceByStudentId(studentId).stream()
            .filter(a -> a.getStatus() == Attendance.Status.PRESENT)
            .count();

        // Total subjects (count of subjects student has attendance records for)
        long totalSubjects = attendanceService.getAttendancePercentagePerSubject(studentId).size();

        // Total days of college (distinct dates in attendance for this student)
        long totalDaysOfCollege = attendanceService.getAttendanceByStudentId(studentId).stream()
            .map(a -> a.getDate())
            .distinct()
            .count();

        // Total notes downloaded (static 0/0 for now)
        String totalNotesDownloaded = "0/0";

        // Overall attendance percentage
        double overallAttendancePercentage = attendanceService.getAttendancePercentage(studentId);

        // Attendance percentage per subject
        var attendancePerSubject = attendanceService.getAttendancePercentagePerSubject(studentId);

        model.addAttribute("studentName", student.getName());
        model.addAttribute("totalLecturesAttended", totalLecturesAttended);
        model.addAttribute("totalSubjects", totalSubjects);
        model.addAttribute("totalDaysOfCollege", totalDaysOfCollege);
        model.addAttribute("totalNotesDownloaded", totalNotesDownloaded);
        model.addAttribute("overallAttendancePercentage", overallAttendancePercentage);
        model.addAttribute("attendancePerSubject", attendancePerSubject);

        return "attendance-summary";
    }
}
