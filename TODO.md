# TODO for Role-Based Authentication Implementation

## Information Gathered
- SecurityConfig.java: Configures role-based access with /teacher/** for ROLE_TEACHER, /student/** for ROLE_STUDENT, login page /login, default success URL /post-login.
- AuthController.java: Handles /login GET, /post-login GET for role-based redirect to /teacher/dashboard or /student/dashboard.
- CustomUserDetailsService.java: Loads users from Student entity using email or rollNumber, sets role as authority.
- Student.java: Entity with role field (UserRole enum).
- UserRole.java: Enum with ROLE_STUDENT, ROLE_TEACHER.
- login.html: Simple login form with username/password, no role selection.
- DataInitializer.java: Initializes sample users with roles.
- student-dashboard.html: Basic student dashboard.
- teacher-dashboard.html: Basic teacher dashboard with management links.
- AttendanceController.java: Has /api/attendance/mark for RFID marking.
- StudentController.java: Handles / GET for home page.

## Plan
1. Update SecurityConfig.java to require authentication for /, making it redirect to /login.
2. Update login.html to include role dropdown (Student/Teacher) and JavaScript to append role to username.
3. Update CustomUserDetailsService.java to split username by ':', extract real username and role, load user, check if role matches, throw exception if not.
4. Update AuthController.java to redirect to /student/home and /teacher/home instead of /student/dashboard and /teacher/dashboard, add new mappings.
5. Update StudentController.java to redirect authenticated users from / to their home page.
6. Test the implementation.

## Dependent Files to be Edited
- src/main/java/com/example/Spring_RFID_Attendece/config/SecurityConfig.java
- src/main/resources/templates/login.html
- src/main/java/com/example/Spring_RFID_Attendece/config/CustomUserDetailsService.java
- src/main/java/com/example/Spring_RFID_Attendece/controller/AuthController.java
- src/main/java/com/example/Spring_RFID_Attendece/controller/StudentController.java

## Followup Steps
- Run the application and test login with role selection.
- Verify redirects to correct home pages.
- Test RFID attendance marking via Postman.
- Ensure role-based access control works.
