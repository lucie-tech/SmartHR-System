package Smart_HR.Employee.dto;

import Smart_HR.Employee.model.LeaveType;
import lombok.Data;

import java.time.LocalDate;

@Data
public class LeaveRequestDto {
    private LeaveType type;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
}
