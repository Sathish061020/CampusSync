package com.anurag.campussync.service;
 
import com.anurag.campussync.dto.request.LoginRequest;
import com.anurag.campussync.dto.request.RegisterRequest;
import com.anurag.campussync.dto.response.AuthResponse;
import com.anurag.campussync.entity.Department;
import com.anurag.campussync.entity.Section;
import com.anurag.campussync.entity.User;
import com.anurag.campussync.enums.Role;
import com.anurag.campussync.exception.BadRequestException;
import com.anurag.campussync.repository.DepartmentRepository;
import com.anurag.campussync.repository.SectionRepository;
import com.anurag.campussync.repository.UserRepository;
import com.anurag.campussync.security.JwtUtils;
import com.anurag.campussync.security.UserDetailsImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
 
import java.time.LocalDateTime;
 
@Service
public class AuthService {
 
    private final AuthenticationManager authManager;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final SectionRepository sectionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final NotificationService notificationService;
 
    public AuthService(AuthenticationManager authManager,
                       UserRepository userRepository,
                       DepartmentRepository departmentRepository,
                       SectionRepository sectionRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtils jwtUtils,
                       NotificationService notificationService) {
        this.authManager = authManager;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.sectionRepository = sectionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.notificationService = notificationService;
    }
 
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getEmail(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
 
        String jwt = jwtUtils.generateJwtToken(authentication);
        String refreshToken = jwtUtils.generateRefreshToken(userDetails.getUsername());
 
        User user = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new BadRequestException("User not found"));
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
 
        String role = userDetails.getAuthorities().iterator().next()
            .getAuthority().replace("ROLE_", "");
        return AuthResponse.of(jwt, refreshToken, userDetails.getId(),
            userDetails.getName(), userDetails.getUsername(),
            role, userDetails.getIsApproved(), user.getProfilePhoto());
    }
 
    @Transactional
    public void registerStudent(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }
        if (request.getRollNumber() != null
                && userRepository.existsByRollNumber(request.getRollNumber())) {
            throw new BadRequestException("Roll number is already registered");
        }
 
        Department department = null;
        if (request.getDepartmentId() != null) {
            department = departmentRepository.findById(request.getDepartmentId())
                .orElse(null);
        }
        Section section = null;
        if (request.getSectionId() != null) {
            section = sectionRepository.findById(request.getSectionId()).orElse(null);
        }
 
        User user = User.builder()
            .name(request.getName())
            .email(request.getEmail())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .role(Role.STUDENT)
            .rollNumber(request.getRollNumber())
            .phone(request.getPhone())
            .department(department)
            .section(section)
            .isApproved(false)
            .isActive(true)
            .build();
        userRepository.save(user);
        notificationService.notifyAdminsNewStudentRegistration(user);
    }
 
    public AuthResponse refreshToken(String refreshToken) {
        if (!jwtUtils.validateJwtToken(refreshToken)) {
            throw new BadRequestException("Invalid refresh token");
        }
        String email = jwtUtils.getEmailFromToken(refreshToken);
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new BadRequestException("User not found"));
        String newToken = jwtUtils.generateTokenFromEmail(email);
        String newRefresh = jwtUtils.generateRefreshToken(email);
        return AuthResponse.of(newToken, newRefresh, user.getId(), user.getName(),
            user.getEmail(), user.getRole().name(), user.getIsApproved(),
            user.getProfilePhoto());
    }
}