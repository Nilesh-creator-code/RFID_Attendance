package com.example.Spring_RFID_Attendece.service;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.Spring_RFID_Attendece.entity.Attendance;
import com.example.Spring_RFID_Attendece.entity.DayOfWeekEnum;
import com.example.Spring_RFID_Attendece.entity.Student;
import com.example.Spring_RFID_Attendece.entity.Subject;
import com.example.Spring_RFID_Attendece.entity.Timetable;
import com.example.Spring_RFID_Attendece.repository.AttendanceRepository;
import com.example.Spring_RFID_Attendece.repository.StudentRepository;
import com.example.Spring_RFID_Attendece.repository.SubjectRepository;
import com.example.Spring_RFID_Attendece.repository.TimetableRepository;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private TimetableRepository timetableRepository;

    @Autowired
    private NotificationService notificationService;

    @Value("${default.subject.id}")
    private Long defaultSubjectId;

    public String markAttendance(String rfidNumber, Long subjectId) {
        Optional<Student> studentOpt = studentRepository.findByRfidNumber(rfidNumber);
        if (studentOpt.isEmpty()) {
            return "Student not found with RFID: " + rfidNumber;
        }

        Optional<Subject> subjectOpt = subjectRepository.findById(subjectId);
        if (subjectOpt.isEmpty()) {
            return "Subject not found with ID: " + subjectId;
        }

        Student student = studentOpt.get();
        Subject subject = subjectOpt.get();
        LocalDate today = LocalDate.now();

        // Check if attendance already marked for today
        Optional<Attendance> existing = attendanceRepository.findByStudentIdAndSubjectIdAndDate(student.getId(), subjectId, today);
        if (existing.isPresent()) {
            return "Attendance already marked for today.";
        }

        // Mark as present
        Attendance attendance = new Attendance();
        attendance.setStudent(student);
        attendance.setSubject(subject);
        attendance.setDate(today);
        attendance.setStatus(Attendance.Status.PRESENT);
        attendance.setTimeMarked(java.time.LocalDateTime.now());

        attendanceRepository.save(attendance);

        // Check for low attendance and create notification
        double attendancePercentage = getAttendancePercentage(student.getId());
        notificationService.checkAndCreateLowAttendanceNotifications(student, attendancePercentage);

        return "Attendance marked successfully for " + student.getName();
    }

    public String markAttendanceByRfid(String rfidNumber) {
        // Auto-detect subject based on current time and day
        Optional<Timetable> timetableOpt = getCurrentTimetable();
        if (timetableOpt.isEmpty()) {
            return "No subject scheduled at this time.";
        }
        Long subjectId = timetableOpt.get().getSubject().getId();
        return markAttendance(rfidNumber, subjectId);
    }

    private Optional<Timetable> getCurrentTimetable() {
        LocalTime now = LocalTime.now();
        java.time.DayOfWeek dayOfWeek = LocalDate.now().getDayOfWeek();
        // Only allow Monday to Friday
        switch (dayOfWeek) {
            case SATURDAY:
            case SUNDAY:
                return Optional.empty();
            default:
                break;
        }
        DayOfWeekEnum dayEnum = DayOfWeekEnum.valueOf(dayOfWeek.name());
        return timetableRepository.findByDayOfWeekAndTime(dayEnum, now);
    }

    public List<Attendance> getAttendanceByStudentId(Long studentId) {
        return attendanceRepository.findByStudentId(studentId);
    }

    public double getAttendancePercentage(Long studentId) {
        long total = attendanceRepository.countTotalByStudentId(studentId);
        if (total == 0) {
            return 0.0;
        }
        long present = attendanceRepository.countPresentByStudentId(studentId);
        return (double) present / total * 100;
    }

    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    public Attendance save(Attendance attendance) {
        return attendanceRepository.save(attendance);
    }

    public java.util.Optional<Subject> getSubjectById(Long subjectId) {
        return subjectRepository.findById(subjectId);
    }

    public List<Attendance> searchAttendance(Long studentId, String from, String to) {
        List<Attendance> all = attendanceRepository.findAll();
        java.util.stream.Stream<Attendance> stream = all.stream();
        if (studentId != null) {
            stream = stream.filter(a -> a.getStudent().getId().equals(studentId));
        }
        if (from != null && !from.isEmpty()) {
            LocalDate fromDate = LocalDate.parse(from);
            stream = stream.filter(a -> !a.getDate().isBefore(fromDate));
        }
        if (to != null && !to.isEmpty()) {
            LocalDate toDate = LocalDate.parse(to);
            stream = stream.filter(a -> !a.getDate().isAfter(toDate));
        }
        return stream.toList();
    }

    // New method to get attendance percentage per subject for a student
    public List<SubjectAttendance> getAttendancePercentagePerSubject(Long studentId) {
        List<Object[]> results = attendanceRepository.findAttendanceCountBySubject(studentId);
        return results.stream().map(obj -> {
            Long subjectId = (Long) obj[0];
            String subjectName = (String) obj[1];
            Long presentCount = (Long) obj[2];
            Long totalCount = (Long) obj[3];
            double percentage = totalCount == 0 ? 0.0 : (double) presentCount / totalCount * 100;
            return new SubjectAttendance(subjectId, subjectName, percentage);
        }).toList();
    }

    // DTO class for subject attendance
    public static class SubjectAttendance {
        private Long subjectId;
        private String subjectName;
        private double attendancePercentage;

        public SubjectAttendance(Long subjectId, String subjectName, double attendancePercentage) {
            this.subjectId = subjectId;
            this.subjectName = subjectName;
            this.attendancePercentage = attendancePercentage;
        }

        public Long getSubjectId() {
            return subjectId;
        }

        public String getSubjectName() {
            return subjectName;
        }

        public double getAttendancePercentage() {
            return attendancePercentage;
        }
    }

    // Method to generate PDF report for a student
    public byte[] generateAttendanceReportPdf(String rfidNumber) throws Exception {
        Optional<Student> studentOpt = studentRepository.findByRfidNumber(rfidNumber);
        if (studentOpt.isEmpty()) {
            throw new Exception("Student not found with RFID: " + rfidNumber);
        }
        Student student = studentOpt.get();
        Long studentId = student.getId();

        // Gather data
        long totalLecturesAttended = getAttendanceByStudentId(studentId).stream()
            .filter(a -> a.getStatus() == Attendance.Status.PRESENT)
            .count();
        long totalSubjects = getAttendancePercentagePerSubject(studentId).size();
        long totalDaysOfCollege = getAttendanceByStudentId(studentId).stream()
            .map(a -> a.getDate())
            .distinct()
            .count();
        double overallAttendancePercentage = getAttendancePercentage(studentId);
        List<SubjectAttendance> attendancePerSubject = getAttendancePercentagePerSubject(studentId);

        // Create PDF
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);

        // Title
        document.add(new Paragraph("Attendance Report")
            .setTextAlignment(TextAlignment.CENTER)
            .setFontSize(20));

        // Student Info
        document.add(new Paragraph("Student Name: " + student.getName()));
        document.add(new Paragraph("RFID: " + student.getRfidNumber()));

        // Summary
        document.add(new Paragraph("Total Lectures Attended: " + totalLecturesAttended));
        document.add(new Paragraph("Total Subjects: " + totalSubjects));
        document.add(new Paragraph("Total Days of College: " + totalDaysOfCollege));
        document.add(new Paragraph("Overall Attendance Percentage: " + String.format("%.2f", overallAttendancePercentage) + "%"));

        // Per Subject Table
        Table table = new Table(UnitValue.createPercentArray(new float[]{3, 2}));
        table.addHeaderCell("Subject");
        table.addHeaderCell("Attendance %");
        for (SubjectAttendance sa : attendancePerSubject) {
            table.addCell(sa.getSubjectName());
            table.addCell(String.format("%.2f", sa.getAttendancePercentage()) + "%");
        }
        document.add(table);

        document.close();
        return baos.toByteArray();
    }

    // Generate CSV report for a student
    public byte[] generateAttendanceReportCsv(String rfidNumber) throws Exception {
        Optional<Student> studentOpt = studentRepository.findByRfidNumber(rfidNumber);
        if (studentOpt.isEmpty()) {
            throw new Exception("Student not found with RFID: " + rfidNumber);
        }
        Student student = studentOpt.get();
        Long studentId = student.getId();

        List<Attendance> records = getAttendanceByStudentId(studentId);
        StringBuilder sb = new StringBuilder();
        sb.append("Date,Subject,Status\n");
        for (Attendance a : records) {
            sb.append(a.getDate()).append(',')
              .append(a.getSubject().getSubjectName()).append(',')
              .append(a.getStatus().name()).append(',')
              .append(a.getTimeMarked()).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }
}
