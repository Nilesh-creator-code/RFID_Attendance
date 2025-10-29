package com.example.Spring_RFID_Attendece.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.example.Spring_RFID_Attendece.entity.Subject;
import com.example.Spring_RFID_Attendece.repository.SubjectRepository;

import jakarta.annotation.PostConstruct;

@Component
public class SubjectInitializer {

    @Autowired
    private SubjectRepository subjectRepository;

    private final List<String> defaultSubjects = Arrays.asList(
        "Spring Boot",
        "Web Development",
        "Network Security",
        "Software Engineering",
        "Agentic AI"
    );

    @PostConstruct
    public void init() {
        for (String subjectName : defaultSubjects) {
            if (subjectRepository.findAll().stream().noneMatch(s -> s.getSubjectName().equalsIgnoreCase(subjectName))) {
                Subject subject = new Subject();
                subject.setSubjectName(subjectName);
                subject.setTotalLectures(200); // Default total lectures
                subjectRepository.save(subject);
            }
        }
    }
}
