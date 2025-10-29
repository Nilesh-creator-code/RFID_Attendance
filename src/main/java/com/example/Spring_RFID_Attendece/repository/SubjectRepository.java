package com.example.Spring_RFID_Attendece.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.Spring_RFID_Attendece.entity.Subject;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
}
