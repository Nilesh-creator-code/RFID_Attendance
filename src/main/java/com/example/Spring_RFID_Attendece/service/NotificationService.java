package com.example.Spring_RFID_Attendece.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Spring_RFID_Attendece.entity.Notification;
import com.example.Spring_RFID_Attendece.entity.Student;
import com.example.Spring_RFID_Attendece.repository.NotificationRepository;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public void createNotification(Student student, String message) {
        Notification notification = new Notification(student, message);
        notificationRepository.save(notification);
    }

    public List<Notification> getNotificationsForStudent(Long studentId) {
        return notificationRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<Notification> getUnreadNotificationsForStudent(Long studentId) {
        return notificationRepository.findByStudentIdAndIsReadFalseOrderByCreatedAtDesc(studentId);
    }

    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification != null) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }
    }

    public void checkAndCreateLowAttendanceNotifications(Student student, double attendancePercentage) {
        if (attendancePercentage < 75.0) {
            String message = String.format("Your attendance is low: %.2f%%. Please improve your attendance.", attendancePercentage);
            createNotification(student, message);
        }
    }
}
