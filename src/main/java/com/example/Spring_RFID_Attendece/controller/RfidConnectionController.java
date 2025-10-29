package com.example.Spring_RFID_Attendece.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Spring_RFID_Attendece.service.AttendanceService;

@RestController
@RequestMapping("/api/rfid")
public class RfidConnectionController {

    @Autowired
    private AttendanceService attendanceService;

    @PostMapping("/mark-attendance")
    public ResponseEntity<Map<String, String>> markAttendanceByRfid(@RequestBody Map<String, String> request) {
        String rfid = request.get("rfid");
        if (rfid == null || rfid.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("acknowledgment", "RFID is required"));
        }
        String result = attendanceService.markAttendanceByRfid(rfid);
        return ResponseEntity.ok(Map.of("acknowledgment", result));
    }
}
