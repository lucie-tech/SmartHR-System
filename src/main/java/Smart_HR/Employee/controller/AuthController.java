package Smart_HR.Employee.controller;

import Smart_HR.Employee.dto.JwtResponse;
import Smart_HR.Employee.dto.LoginRequest;
import Smart_HR.Employee.dto.MessageResponse;
import Smart_HR.Employee.dto.SignupRequest;
import Smart_HR.Employee.model.Role;
import Smart_HR.Employee.model.User;
import Smart_HR.Employee.repository.UserRepository;
import Smart_HR.Employee.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        
        User userDetails = (User) authentication.getPrincipal();    

        return ResponseEntity.ok(new JwtResponse(jwt, 
                                                 userDetails.getId(), 
                                                 userDetails.getEmail(), 
                                                 userDetails.getRole().name()));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@RequestBody SignupRequest signUpRequest) {
        if (userRepository.findByEmail(signUpRequest.getEmail()).isPresent()) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Error: Email is already in use!"));
        }

        long count = userRepository.count() + 1;
        String generatedId = String.format("EMP%03d", count);

        while (userRepository.findByEmployeeId(generatedId).isPresent()) {
            count++;
            generatedId = String.format("EMP%03d", count);
        }

        User user = User.builder()
                .employeeId(generatedId)
                .fullName(signUpRequest.getFullName())
                .email(signUpRequest.getEmail())
                .password(encoder.encode(signUpRequest.getPassword()))
                .build();

        user.setRole(Role.ROLE_EMPLOYEE);
        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse("User registered successfully! Your Employee ID is: " + generatedId));
    }
}
