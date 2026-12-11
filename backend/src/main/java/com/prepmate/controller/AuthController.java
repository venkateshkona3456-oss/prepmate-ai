package com.prepmate.controller;

import com.prepmate.dto.RequestDtos.LoginRequest;
import com.prepmate.dto.RequestDtos.ProfileUpdateRequest;
import com.prepmate.dto.RequestDtos.RegisterRequest;
import com.prepmate.dto.RequestDtos.TargetRoleUpdateRequest;
import com.prepmate.model.DailyTask;
import com.prepmate.model.User;
import com.prepmate.repository.DailyTaskRepository;
import com.prepmate.repository.UserRepository;
import com.prepmate.security.JwtService;
import com.prepmate.service.GamificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final DailyTaskRepository dailyTaskRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final GamificationService gamificationService;

    public AuthController(
            UserRepository userRepository,
            DailyTaskRepository dailyTaskRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            GamificationService gamificationService
    ) {
        this.userRepository = userRepository;
        this.dailyTaskRepository = dailyTaskRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.gamificationService = gamificationService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        String fullName = req.fullName().trim();

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "An account with this email already exists."));
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole("STUDENT");
        user.setPoints(10);
        user.setStreakDays(1);
        user.setLastActiveDate(LocalDate.now());
        user.setActive(true);
        user.setCollege(req.college() != null && !req.college().isBlank() ? req.college().trim() : null);
        user.setBranch(req.branch() != null && !req.branch().isBlank() ? req.branch().trim() : "Computer Science");
        if (req.graduationYear() != null) {
            user.setGraduationYear(req.graduationYear());
        }
        if (req.targetRole() != null && !req.targetRole().isBlank()) {
            user.setTargetRole(req.targetRole().trim());
        }
        if (req.targetCompanies() != null && !req.targetCompanies().isBlank()) {
            user.setTargetCompanies(req.targetCompanies().trim());
        }

        User saved = userRepository.save(user);

        // Seed starter personal task for the new student
        DailyTask t1 = new DailyTask();
        t1.setUserId(saved.getId());
        t1.setTitle("Complete 5 Quantitative Aptitude Questions");
        t1.setCategory("APTITUDE");
        t1.setEstimatedMinutes(20);
        t1.setTaskDate(LocalDate.now());
        dailyTaskRepository.save(t1);

        String token = jwtService.generateToken(saved.getId(), saved.getEmail(), saved.getRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("token", token, "user", saved));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password."));
        }
        if (Boolean.FALSE.equals(user.getActive())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Account is deactivated. Please contact your placement admin."));
        }

        if ("STUDENT".equalsIgnoreCase(user.getRole())) {
            user = gamificationService.recordDailyActivity(user.getId(), 0);
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
        return ResponseEntity.ok(Map.of("token", token, "user", user));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return userRepository.findById(userId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(Authentication auth, @Valid @RequestBody ProfileUpdateRequest req) {
        Long userId = (Long) auth.getPrincipal();
        return userRepository.findById(userId).map(user -> {
            user.setFullName(req.fullName().trim());
            user.setCollege(req.college() != null ? req.college().trim() : null);
            user.setBranch(req.branch() != null ? req.branch().trim() : null);
            user.setGraduationYear(req.graduationYear());
            user.setTargetRole(req.targetRole().trim());
            if (req.targetCompanies() != null && !req.targetCompanies().isBlank()) {
                user.setTargetCompanies(req.targetCompanies().trim());
            }
            return ResponseEntity.ok(userRepository.save(user));
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PatchMapping("/target-role")
    public ResponseEntity<?> updateTargetRole(Authentication auth, @Valid @RequestBody TargetRoleUpdateRequest req) {
        Long userId = (Long) auth.getPrincipal();
        return userRepository.findById(userId).map(user -> {
            user.setTargetRole(req.targetRole().trim());
            return ResponseEntity.ok(userRepository.save(user));
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}
