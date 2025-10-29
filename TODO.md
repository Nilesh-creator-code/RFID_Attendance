# TODO List for Restricting Timetable Lectures to Monday-Friday

- [x] Create DayOfWeekEnum.java with MONDAY to FRIDAY values
- [x] Update Timetable.java to use DayOfWeekEnum instead of String for dayOfWeek
- [x] Update TimetableRepository.java to use DayOfWeekEnum in query
- [x] Update TimetableInitializer.java to use DayOfWeekEnum and add entries for Mon-Fri
- [x] Update AttendanceService.java to handle DayOfWeekEnum and restrict to weekdays
