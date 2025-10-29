package com.example.Spring_RFID_Attendece.config;

import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.example.Spring_RFID_Attendece.entity.DayOfWeekEnum;
import com.example.Spring_RFID_Attendece.entity.Subject;
import com.example.Spring_RFID_Attendece.entity.Timetable;
import com.example.Spring_RFID_Attendece.repository.SubjectRepository;
import com.example.Spring_RFID_Attendece.repository.TimetableRepository;

import jakarta.annotation.PostConstruct;

@Component
public class TimetableInitializer {

    @Autowired
    private TimetableRepository timetableRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @PostConstruct
    public void init() {
        if (timetableRepository.count() > 0) {
            return; // Already initialized
        }

        List<Subject> subjects = subjectRepository.findAll();

        // Example timetable entries for Monday to Friday
        addTimetableEntry(subjects, "Spring Boot", DayOfWeekEnum.MONDAY, LocalTime.of(7, 0), LocalTime.of(8, 0));
        addTimetableEntry(subjects, "Web Development", DayOfWeekEnum.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 0));
        addTimetableEntry(subjects, "Network Security", DayOfWeekEnum.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0));
        addTimetableEntry(subjects, "Software Engineering", DayOfWeekEnum.MONDAY, LocalTime.of(10, 0), LocalTime.of(11, 0));
        addTimetableEntry(subjects, "Agentic AI", DayOfWeekEnum.MONDAY, LocalTime.of(11, 0), LocalTime.of(12, 0));

        addTimetableEntry(subjects, "Spring Boot", DayOfWeekEnum.TUESDAY, LocalTime.of(7, 0), LocalTime.of(8, 0));
        addTimetableEntry(subjects, "Web Development", DayOfWeekEnum.TUESDAY, LocalTime.of(8, 0), LocalTime.of(9, 0));
        addTimetableEntry(subjects, "Network Security", DayOfWeekEnum.TUESDAY, LocalTime.of(9, 0), LocalTime.of(10, 0));
        addTimetableEntry(subjects, "Software Engineering", DayOfWeekEnum.TUESDAY, LocalTime.of(10, 0), LocalTime.of(11, 0));
        addTimetableEntry(subjects, "Agentic AI", DayOfWeekEnum.TUESDAY, LocalTime.of(11, 0), LocalTime.of(12, 0));

        addTimetableEntry(subjects, "Spring Boot", DayOfWeekEnum.WEDNESDAY, LocalTime.of(7, 0), LocalTime.of(8, 0));
        addTimetableEntry(subjects, "Web Development", DayOfWeekEnum.WEDNESDAY, LocalTime.of(8, 0), LocalTime.of(9, 0));
        addTimetableEntry(subjects, "Network Security", DayOfWeekEnum.WEDNESDAY, LocalTime.of(9, 0), LocalTime.of(10, 0));
        addTimetableEntry(subjects, "Software Engineering", DayOfWeekEnum.WEDNESDAY, LocalTime.of(10, 0), LocalTime.of(11, 0));
        addTimetableEntry(subjects, "Agentic AI", DayOfWeekEnum.WEDNESDAY, LocalTime.of(11, 0), LocalTime.of(12, 0));

        addTimetableEntry(subjects, "Spring Boot", DayOfWeekEnum.THURSDAY, LocalTime.of(7, 0), LocalTime.of(8, 0));
        addTimetableEntry(subjects, "Web Development", DayOfWeekEnum.THURSDAY, LocalTime.of(8, 0), LocalTime.of(9, 0));
        addTimetableEntry(subjects, "Network Security", DayOfWeekEnum.THURSDAY, LocalTime.of(9, 0), LocalTime.of(10, 0));
        addTimetableEntry(subjects, "Software Engineering", DayOfWeekEnum.THURSDAY, LocalTime.of(10, 0), LocalTime.of(11, 0));
        addTimetableEntry(subjects, "Agentic AI", DayOfWeekEnum.THURSDAY, LocalTime.of(11, 0), LocalTime.of(12, 0));

        addTimetableEntry(subjects, "Spring Boot", DayOfWeekEnum.FRIDAY, LocalTime.of(7, 0), LocalTime.of(8, 0));
        addTimetableEntry(subjects, "Web Development", DayOfWeekEnum.FRIDAY, LocalTime.of(8, 0), LocalTime.of(9, 0));
        addTimetableEntry(subjects, "Network Security", DayOfWeekEnum.FRIDAY, LocalTime.of(9, 0), LocalTime.of(10, 0));
        addTimetableEntry(subjects, "Software Engineering", DayOfWeekEnum.FRIDAY, LocalTime.of(10, 0), LocalTime.of(11, 0));
        addTimetableEntry(subjects, "Agentic AI", DayOfWeekEnum.FRIDAY, LocalTime.of(11, 0), LocalTime.of(12, 0));

        // You can add more days and subjects as needed
    }

    private void addTimetableEntry(List<Subject> subjects, String subjectName, DayOfWeekEnum dayOfWeek, LocalTime startTime, LocalTime endTime) {
        Subject subject = subjects.stream()
            .filter(s -> s.getSubjectName().equalsIgnoreCase(subjectName))
            .findFirst()
            .orElse(null);
        if (subject == null) {
            return;
        }
        Timetable timetable = new Timetable();
        timetable.setSubject(subject);
        timetable.setDayOfWeek(dayOfWeek);
        timetable.setStartTime(startTime);
        timetable.setEndTime(endTime);
        timetableRepository.save(timetable);
    }
}
