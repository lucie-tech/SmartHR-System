package Smart_HR.Employee.controller;

import Smart_HR.Employee.dto.LeaveRequestDto;
import Smart_HR.Employee.dto.LeaveResponseDto;
import Smart_HR.Employee.dto.MessageResponse;
import Smart_HR.Employee.model.LeaveRequest;
import Smart_HR.Employee.model.LeaveStatus;
import Smart_HR.Employee.model.User;
import Smart_HR.Employee.repository.LeaveRequestRepository;
import Smart_HR.Employee.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/leaves")
@CrossOrigin(origins = "*", maxAge = 3600)
public class LeaveController {

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/apply")
    public ResponseEntity<?> applyForLeave(@RequestBody LeaveRequestDto dto, Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        LeaveRequest leaveRequest = LeaveRequest.builder()
                .employee(user)
                .type(dto.getType())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .reason(dto.getReason())
                .status(LeaveStatus.PENDING)
                .appliedAt(LocalDateTime.now())
                .build();

        leaveRequestRepository.save(leaveRequest);
        return ResponseEntity.ok(new MessageResponse("Leave requested successfully."));
    }

    @GetMapping("/my-history")
    public ResponseEntity<List<LeaveResponseDto>> getMyLeaves(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        List<LeaveResponseDto> leaves = leaveRequestRepository.findByEmployeeId(user.getId())
                .stream()
                .map(LeaveResponseDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(leaves);
    }

    @GetMapping("/")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR_MANAGER') or hasRole('DEPARTMENT_MANAGER')")
    public ResponseEntity<List<LeaveResponseDto>> getAllLeaves() {
        List<LeaveResponseDto> leaves = leaveRequestRepository.findAll()
                .stream()
                .map(LeaveResponseDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(leaves);
    }

    @PutMapping("/{id}/process")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR_MANAGER') or hasRole('DEPARTMENT_MANAGER')")
    public ResponseEntity<?> processLeave(@PathVariable Long id, @RequestParam LeaveStatus status, Authentication authentication) {
        User processor = userRepository.findByEmail(authentication.getName()).orElseThrow();
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave not found"));

        leaveRequest.setStatus(status);
        leaveRequest.setProcessedAt(LocalDateTime.now());
        leaveRequest.setProcessedBy(processor);

        leaveRequestRepository.save(leaveRequest);
        return ResponseEntity.ok(new MessageResponse("Leave request " + status.name().toLowerCase() + " successfully."));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateLeaveRequest(@PathVariable Long id, @RequestBody LeaveRequestDto dto, Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave request not found"));

        if (!leaveRequest.getEmployee().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(new MessageResponse("You are not authorized to update this leave request"));
        }

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            return ResponseEntity.badRequest().body(new MessageResponse("Cannot update a leave request that is already " + leaveRequest.getStatus().name().toLowerCase()));
        }

        leaveRequest.setType(dto.getType());
        leaveRequest.setStartDate(dto.getStartDate());
        leaveRequest.setEndDate(dto.getEndDate());
        leaveRequest.setReason(dto.getReason());

        leaveRequestRepository.save(leaveRequest);
        return ResponseEntity.ok(new MessageResponse("Leave request updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLeaveRequest(@PathVariable Long id, Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave request not found"));

        if (!leaveRequest.getEmployee().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(new MessageResponse("You are not authorized to delete this leave request"));
        }

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            return ResponseEntity.badRequest().body(new MessageResponse("Cannot delete a leave request that is already " + leaveRequest.getStatus().name().toLowerCase()));
        }

        leaveRequestRepository.delete(leaveRequest);
        return ResponseEntity.ok(new MessageResponse("Leave request deleted successfully"));
    }
}
