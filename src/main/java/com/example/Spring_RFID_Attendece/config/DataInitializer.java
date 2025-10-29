package com.example.Spring_RFID_Attendece.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.Spring_RFID_Attendece.entity.Student;
import com.example.Spring_RFID_Attendece.entity.UserRole;
import com.example.Spring_RFID_Attendece.repository.StudentRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(StudentRepository studentRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (studentRepository.findAll().isEmpty()) {
                Student teacher = new Student();
                teacher.setName("Teacher One");
                teacher.setRollNumber("T001");
                teacher.setRfidNumber("RFID-TEACHER");
                teacher.setEmail("teacher@example.com");
                teacher.setPassword(passwordEncoder.encode("password"));
                teacher.setRole(UserRole.ROLE_TEACHER);
                studentRepository.save(teacher);

                Student student1 = new Student();
                student1.setName("Student One");
                student1.setRollNumber("S001");
                student1.setRfidNumber("RFID12345");
                student1.setEmail("student@example.com");
                student1.setPassword(passwordEncoder.encode("password"));
                student1.setRole(UserRole.ROLE_STUDENT);
                studentRepository.save(student1);

                Student student2 = new Student();
                student2.setName("Student Two");
                student2.setRollNumber("S002");
                student2.setRfidNumber("RFID67890");
                student2.setEmail("student2@example.com");
                student2.setPassword(passwordEncoder.encode("password"));
                student2.setRole(UserRole.ROLE_STUDENT);
                studentRepository.save(student2);

                Student student3 = new Student();
                student3.setName("Student Three");
                student3.setRollNumber("S003");
                student3.setRfidNumber("RFID11111");
                student3.setEmail("student3@example.com");
                student3.setPassword(passwordEncoder.encode("password"));
                student3.setRole(UserRole.ROLE_STUDENT);
                studentRepository.save(student3);
            }
        };
    }
}


