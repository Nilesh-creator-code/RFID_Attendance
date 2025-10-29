package com.example.Spring_RFID_Attendece.repository;

import java.time.LocalTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.Spring_RFID_Attendece.entity.DayOfWeekEnum;
import com.example.Spring_RFID_Attendece.entity.Timetable;

public interface TimetableRepository extends JpaRepository<Timetable, Long> {
    @Query("SELECT t FROM Timetable t WHERE t.dayOfWeek = :dayOfWeek AND t.startTime <= :currentTime AND t.endTime > :currentTime")
    Optional<Timetable> findByDayOfWeekAndTime(@Param("dayOfWeek") DayOfWeekEnum dayOfWeek, @Param("currentTime") LocalTime currentTime);
}
