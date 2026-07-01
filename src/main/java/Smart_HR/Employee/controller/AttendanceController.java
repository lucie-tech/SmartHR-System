package Smart_HR.Employee.controller;

import Smart_HR.Employee.dto.MessageResponse;
import Smart_HR.Employee.model.Attendance;
import Smart_HR.Employee.model.AttendanceStatus;
import Smart_HR.Employee.model.User;
import Smart_HR.Employee.repository.AttendanceRepository;
import Smart_HR.Employee.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AttendanceController {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/mark")
    public ResponseEntity<?> markAttendance(@RequestParam AttendanceStatus status, Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        
        Attendance attendance = Attendance.builder()
                .employee(user)
                .date(LocalDate.now())
                .status(status)
                .build();
                
        attendanceRepository.save(attendance);
        return ResponseEntity.ok(new MessageResponse("Attendance marked as " + status));
    }

    @GetMapping("/my-summary")
    public ResponseEntity<Map<String, Object>> getMyMonthlySummary(
            @RequestParam int year, 
            @RequestParam int month, 
            Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        return generateSummary(user.getId(), year, month);
    }

    @GetMapping("/employee/{id}/summary")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR_MANAGER') or hasRole('DEPARTMENT_MANAGER')")
    public ResponseEntity<Map<String, Object>> getEmployeeMonthlySummary(
            @PathVariable Long id,
            @RequestParam int year, 
            @RequestParam int month) {
        return generateSummary(id, year, month);
    }

    private ResponseEntity<Map<String, Object>> generateSummary(Long employeeId, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<Attendance> attendances = attendanceRepository.findByEmployeeIdAndDateBetween(employeeId, startDate, endDate);

        long present = attendances.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count();
        long absent = attendances.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count();
        long onLeave = attendances.stream().filter(a -> a.getStatus() == AttendanceStatus.ON_LEAVE).count();

        Map<String, Object> summary = new HashMap<>();
        summary.put("employeeId", employeeId);
        summary.put("year", year);
        summary.put("month", month);
        summary.put("daysPresent", present);
        summary.put("daysAbsent", absent);
        summary.put("daysOnLeave", onLeave);
        summary.put("totalRecordedDays", attendances.size());

        return ResponseEntity.ok(summary);
    }
}
