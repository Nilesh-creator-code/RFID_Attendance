package com.example.Spring_RFID_Attendece.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.Spring_RFID_Attendece.entity.Notification;
import com.example.Spring_RFID_Attendece.entity.Student;
import com.example.Spring_RFID_Attendece.repository.StudentRepository;
import com.example.Spring_RFID_Attendece.service.NotificationService;

@Controller
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private StudentRepository studentRepository;

    @GetMapping("/student/notifications")
    public String getNotifications(Authentication auth, Model model) {
        String username = auth.getName();
        Student student = studentRepository.findByEmail(username)
                .or(() -> studentRepository.findByRollNumber(username))
                .orElseThrow();
        List<Notification> notifications = notificationService.getNotificationsForStudent(student.getId());
        model.addAttribute("notifications", notifications);
        return "notifications";
    }

    @PostMapping("/student/notifications/{id}/read")
    public String markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return "redirect:/student/notifications";
    }
}
