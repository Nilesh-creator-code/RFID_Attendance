package com.example.Spring_RFID_Attendece.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.Spring_RFID_Attendece.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByRfidNumber(String rfidNumber);

    Optional<Student> findByEmail(String email);

    Optional<Student> findByRollNumber(String rollNumber);
}
