package com.example.Spring_RFID_Attendece.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.Spring_RFID_Attendece.entity.Attendance;
import com.example.Spring_RFID_Attendece.service.AttendanceService;
import com.example.Spring_RFID_Attendece.service.StudentService;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private StudentService studentService;

    @PostMapping("/mark")
    public ResponseEntity<Map<String, String>> markAttendance(@RequestBody Map<String, Object> request) {
        String rfidNumber = (String) request.get("rfidNumber");
        Long subjectId = Long.valueOf(request.get("subjectId").toString());

        String result = attendanceService.markAttendance(rfidNumber, subjectId);
        return ResponseEntity.ok(Map.of("message", result));
    }

    @GetMapping("/student/{id}")
    public ResponseEntity<List<Attendance>> getAttendanceByStudent(@PathVariable Long id) {
        List<Attendance> attendance = attendanceService.getAttendanceByStudentId(id);
        return ResponseEntity.ok(attendance);
    }

    @GetMapping("/percentage/{id}")
    public ResponseEntity<Map<String, Double>> getAttendancePercentage(@PathVariable Long id) {
        double percentage = attendanceService.getAttendancePercentage(id);
        return ResponseEntity.ok(Map.of("percentage", percentage));
    }

    // New endpoint to get attendance summary by RFID number (static RFID for now)
    @GetMapping("/summary")
    public ResponseEntity<?> getAttendanceSummary() {
        // Static RFID number for testing
        String rfidNumber = "1234567890";
        // Change this to an existing RFID in your DB

        var studentOpt = studentService.getStudentByRfid(rfidNumber);
        if (studentOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Student not found with RFID: " + rfidNumber));
        }
        var student = studentOpt.get();
        Long studentId = student.getId();

        // Total lectures attended (present count)
        long totalLecturesAttended = attendanceService.getAttendanceByStudentId(studentId).stream()
            .filter(a -> a.getStatus() == Attendance.Status.PRESENT)
            .count();

        // Total subjects (count of subjects student has attendance records for)
        long totalSubjects = attendanceService.getAttendancePercentagePerSubject(studentId).size();

        // Total days of college (for simplicity, count distinct dates in attendance table for this student)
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

        // Build response map
        var response = Map.of(
            "studentName", student.getName(),
            "totalLecturesAttended", totalLecturesAttended,
            "totalSubjects", totalSubjects,
            "totalDaysOfCollege", totalDaysOfCollege,
            "totalNotesDownloaded", totalNotesDownloaded,
            "overallAttendancePercentage", overallAttendancePercentage,
            "attendancePerSubject", attendancePerSubject
        );

        return ResponseEntity.ok(response);
    }

    // Endpoint to download attendance report as PDF
    @GetMapping("/download-pdf")
    public ResponseEntity<byte[]> downloadAttendanceReportPdf(@RequestParam("rfid") String rfid) {
        try {
            byte[] pdfContent = attendanceService.generateAttendanceReportPdf(rfid);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "attendance_report.pdf");
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfContent);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
