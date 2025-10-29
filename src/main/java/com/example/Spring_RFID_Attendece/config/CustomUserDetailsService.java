package com.example.Spring_RFID_Attendece.config;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.Spring_RFID_Attendece.entity.Student;
import com.example.Spring_RFID_Attendece.repository.StudentRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final StudentRepository studentRepository;

    public CustomUserDetailsService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String[] parts = username.split(":", 2);
        String realUsername = parts[0];
        String role = parts.length > 1 ? parts[1] : "STUDENT";

        Student student = studentRepository.findByEmail(realUsername)
            .or(() -> studentRepository.findByRollNumber(realUsername))
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + realUsername));

        String userRole = student.getRole().name();
        if (!("ROLE_" + role.toUpperCase()).equals(userRole)) {
            throw new UsernameNotFoundException("Invalid credentials or role");
        }

        return new User(
            student.getEmail() != null ? student.getEmail() : student.getRollNumber(),
            student.getPassword() != null ? student.getPassword() : "",
            List.of(new SimpleGrantedAuthority(userRole))
        );
    }
}


