package Smart_HR.Employee.controller;

import Smart_HR.Employee.dto.MessageResponse;
import Smart_HR.Employee.dto.UserDto;
import Smart_HR.Employee.model.User;
import Smart_HR.Employee.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*", maxAge = 3600)
public class EmployeeController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder encoder;

    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .map(user -> ResponseEntity.ok(UserDto.from(user)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateProfile(@RequestBody UserDto updatedUser, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (updatedUser.getFullName() != null && !updatedUser.getFullName().isBlank()) {
            user.setFullName(updatedUser.getFullName());
        }
        if (updatedUser.getContactInfo() != null) {
            user.setContactInfo(updatedUser.getContactInfo());
        }

        userRepository.save(user);
        return ResponseEntity.ok(UserDto.from(user));
    }

    @PutMapping("/me/password")
    public ResponseEntity<?> updateMyPassword(@RequestBody java.util.Map<String, String> body, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String currentPassword = body.get("currentPassword");
        String newPassword = body.get("newPassword");

        if (currentPassword == null || currentPassword.isBlank() || newPassword == null || newPassword.isBlank()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Both current and new passwords are required"));
        }

        if (!encoder.matches(currentPassword, user.getPassword())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Incorrect current password"));
        }

        user.setPassword(encoder.encode(newPassword));
        userRepository.save(user);
        return ResponseEntity.ok(new MessageResponse("Password updated successfully"));
    }

    @GetMapping({"", "/"})
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR_MANAGER')")
    public ResponseEntity<List<UserDto>> getAllEmployees() {
        List<UserDto> users = userRepository.findAll().stream()
                .map(UserDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @PostMapping("/")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR_MANAGER') or hasRole('RECRUITER')")
    public ResponseEntity<?> addEmployee(@RequestBody User newUser) {
        if (userRepository.findByEmail(newUser.getEmail()).isPresent() ||
            userRepository.findByEmployeeId(newUser.getEmployeeId()).isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email or Employee ID already exists!"));
        }
        newUser.setPassword(encoder.encode(newUser.getPassword()));
        userRepository.save(newUser);
        return ResponseEntity.ok(new MessageResponse("Employee created successfully!"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR_MANAGER')")
    public ResponseEntity<?> updateEmployee(@PathVariable Long id, @RequestBody UserDto userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (userDetails.getFullName() != null) user.setFullName(userDetails.getFullName());
        if (userDetails.getEmail() != null) user.setEmail(userDetails.getEmail());
        if (userDetails.getContactInfo() != null) user.setContactInfo(userDetails.getContactInfo());
        if (userDetails.getJobTitle() != null) user.setJobTitle(userDetails.getJobTitle());
        if (userDetails.getEmploymentStatus() != null) user.setEmploymentStatus(userDetails.getEmploymentStatus());

        userRepository.save(user);
        return ResponseEntity.ok(UserDto.from(user));
    }

    @PutMapping("/{id}/password")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR_MANAGER')")
    public ResponseEntity<?> updateEmployeePassword(@PathVariable Long id, @RequestBody java.util.Map<String, String> body) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        String newPassword = body.get("password");
        if (newPassword == null || newPassword.isBlank()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Password cannot be empty"));
        }
        user.setPassword(encoder.encode(newPassword));
        userRepository.save(user);
        return ResponseEntity.ok(new MessageResponse("Password updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR_MANAGER')")
    public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new MessageResponse("Employee not found"));
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("Employee deleted successfully"));
    }
}
