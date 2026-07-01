package Smart_HR.Employee.dto;

import Smart_HR.Employee.model.LeaveRequest;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class LeaveResponseDto {
    private Long id;
    private String type;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private String status;
    private LocalDateTime appliedAt;
    private LocalDateTime processedAt;
    private String employeeName;
    private String employeeId;
    private String processedByName;

    public static LeaveResponseDto from(LeaveRequest lr) {
        LeaveResponseDto dto = new LeaveResponseDto();
        dto.setId(lr.getId());
        dto.setType(lr.getType() != null ? lr.getType().name() : null);
        dto.setStartDate(lr.getStartDate());
        dto.setEndDate(lr.getEndDate());
        dto.setReason(lr.getReason());
        dto.setStatus(lr.getStatus() != null ? lr.getStatus().name() : null);
        dto.setAppliedAt(lr.getAppliedAt());
        dto.setProcessedAt(lr.getProcessedAt());
        if (lr.getEmployee() != null) {
            dto.setEmployeeName(lr.getEmployee().getFullName());
            dto.setEmployeeId(lr.getEmployee().getEmployeeId());
        }
        if (lr.getProcessedBy() != null) {
            dto.setProcessedByName(lr.getProcessedBy().getFullName());
        }
        return dto;
    }
}
