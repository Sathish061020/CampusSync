package com.anurag.campussync.service;
 
import com.anurag.campussync.entity.User;
import com.anurag.campussync.exception.BadRequestException;
import com.anurag.campussync.exception.ResourceNotFoundException;
import com.anurag.campussync.repository.UserRepository;
import com.anurag.campussync.security.UserDetailsImpl;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
 
import java.util.Map;
 
@Service
public class UserService {
 
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;
 
    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       FileStorageService fileStorageService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileStorageService = fileStorageService;
    }
 
    public User getCurrentUser() {
        UserDetailsImpl principal = (UserDetailsImpl)
            SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findById(principal.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
    }
 
    public User getUserById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
 
    @Transactional
    public User updateProfile(Long userId, Map<String, String> updates) {
        User user = getUserById(userId);
        updates.forEach((key, value) -> {
            switch (key) {
                case "name"          -> user.setName(value);
                case "phone"         -> user.setPhone(value);
                case "skills"        -> user.setSkills(value);
                case "githubUrl"     -> user.setGithubUrl(value);
                case "linkedinUrl"   -> user.setLinkedinUrl(value);
                case "portfolioUrl"  -> user.setPortfolioUrl(value);
                case "achievements"  -> user.setAchievements(value);
                case "designation"   -> user.setDesignation(value);
                case "specialization"-> user.setSpecialization(value);
                case "researchAreas" -> user.setResearchAreas(value);
            }
        });
        return userRepository.save(user);
    }
 
    @Transactional
    public String uploadProfilePhoto(Long userId, MultipartFile file) {
        User user = getUserById(userId);
        String path = fileStorageService.uploadUserPhoto(userId, file);
        user.setProfilePhoto(path);
        userRepository.save(user);
        return path;
    }
 
    @Transactional
    public String uploadResume(Long userId, MultipartFile file) {
        User user = getUserById(userId);
        String path = fileStorageService.uploadResume(userId, file);
        user.setResumePath(path);
        userRepository.save(user);
        return path;
    }
 
    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = getUserById(userId);
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}