package Smart_HR.Employee.dto;

import Smart_HR.Employee.model.User;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UserDto {
    private Long id;
    private String employeeId;
    private String fullName;
    private String email;
    private String jobTitle;
    private String contactInfo;
    private LocalDate dateOfHire;
    private String employmentStatus;
    private String profilePhotoUrl;
    private String role;
    private String departmentName;
    private boolean active;
    private int annualLeaveBalance;
    private int sickLeaveBalance;

    public static UserDto from(User u) {
        UserDto dto = new UserDto();
        dto.setId(u.getId());
        dto.setEmployeeId(u.getEmployeeId());
        dto.setFullName(u.getFullName());
        dto.setEmail(u.getEmail());
        dto.setJobTitle(u.getJobTitle());
        dto.setContactInfo(u.getContactInfo());
        dto.setDateOfHire(u.getDateOfHire());
        dto.setEmploymentStatus(u.getEmploymentStatus());
        dto.setProfilePhotoUrl(u.getProfilePhotoUrl());
        dto.setRole(u.getRole() != null ? u.getRole().name() : null);
        dto.setDepartmentName(u.getDepartment() != null ? u.getDepartment().getName() : null);
        dto.setActive(u.isActive());
        dto.setAnnualLeaveBalance(u.getAnnualLeaveBalance());
        dto.setSickLeaveBalance(u.getSickLeaveBalance());
        return dto;
    }
}
