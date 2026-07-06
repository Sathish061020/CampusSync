package com.anurag.campussync.service;

import com.anurag.campussync.entity.*;
import com.anurag.campussync.enums.Role;
import com.anurag.campussync.exception.BadRequestException;
import com.anurag.campussync.exception.ResourceNotFoundException;
import com.anurag.campussync.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;
    private final DepartmentRepository departmentRepository;
    private final SectionRepository sectionRepository;
    private final ProjectRepository projectRepository;
    private final TeamRepository teamRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLogService;
    private final NotificationService notificationService;

    public AdminService(UserRepository userRepository, SchoolRepository schoolRepository,
                        DepartmentRepository departmentRepository, SectionRepository sectionRepository,
                        ProjectRepository projectRepository, TeamRepository teamRepository,
                        PasswordEncoder passwordEncoder, ActivityLogService activityLogService,
                        NotificationService notificationService) {
        this.userRepository = userRepository;
        this.schoolRepository = schoolRepository;
        this.departmentRepository = departmentRepository;
        this.sectionRepository = sectionRepository;
        this.projectRepository = projectRepository;
        this.teamRepository = teamRepository;
        this.passwordEncoder = passwordEncoder;
        this.activityLogService = activityLogService;
        this.notificationService = notificationService;
    }

    // ---- School Management ----

    @Transactional
    public School createSchool(String name, String code, String description, User admin) {
        if (schoolRepository.existsByName(name)) throw new BadRequestException("School already exists");
        School school = School.builder().name(name).code(code).description(description).build();
        School saved = schoolRepository.save(school);
        activityLogService.log(admin, "SCHOOL_CREATED", "School created: " + name, "School", saved.getId());
        return saved;
    }

    public List<School> getAllSchools() { return schoolRepository.findAll(); }

    @Transactional
    public School updateSchool(Long id, String name, String code, String description) {
        School school = schoolRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("School not found"));
        school.setName(name);
        school.setCode(code);
        school.setDescription(description);
        return schoolRepository.save(school);
    }

    // ---- Department Management ----

    @Transactional
    public Department createDepartment(Long schoolId, String name, String code, String description, User admin) {
        School school = schoolRepository.findById(schoolId)
            .orElseThrow(() -> new ResourceNotFoundException("School not found"));
        if (departmentRepository.existsByNameAndSchoolId(name, schoolId))
            throw new BadRequestException("Department already exists in this school");
        Department dept = Department.builder().name(name).code(code).description(description).school(school).build();
        Department saved = departmentRepository.save(dept);
        activityLogService.log(admin, "DEPT_CREATED", "Department created: " + name, "Department", saved.getId());
        return saved;
    }

    public List<Department> getDepartmentsBySchool(Long schoolId) {
        return departmentRepository.findBySchoolId(schoolId);
    }

    // ---- Section Management ----

    @Transactional
    public Section createSection(Long deptId, String name, String academicYear,
                                  Integer maxTeamSize, Integer minTeamSize, User admin) {
        Department dept = departmentRepository.findById(deptId)
            .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        if (sectionRepository.existsByNameAndDepartmentId(name, deptId))
            throw new BadRequestException("Section already exists in this department");
        Section section = Section.builder()
            .name(name).academicYear(academicYear)
            .maxTeamSize(maxTeamSize != null ? maxTeamSize : 4)
            .minTeamSize(minTeamSize != null ? minTeamSize : 2)
            .department(dept).build();
        return sectionRepository.save(section);
    }

    // ---- Staff Management ----

    @Transactional
    public User createStaff(String name, String email, String password, Role role,
                             Long schoolId, Long departmentId, String facultyId,
                             String designation, User admin) {
        if (userRepository.existsByEmail(email)) throw new BadRequestException("Email already exists");
        if (!List.of(Role.SCHOOL_DEAN, Role.HOD, Role.FACULTY, Role.CLASS_INCHARGE).contains(role))
            throw new BadRequestException("Invalid staff role");

        School school = schoolId != null ? schoolRepository.findById(schoolId).orElse(null) : null;
        Department department = departmentId != null ? departmentRepository.findById(departmentId).orElse(null) : null;

        User user = User.builder()
            .name(name).email(email)
            .passwordHash(passwordEncoder.encode(password))
            .role(role).school(school).department(department)
            .facultyId(facultyId).designation(designation)
            .isApproved(true).isActive(true)
            .build();
        User saved = userRepository.save(user);
        activityLogService.log(admin, "STAFF_CREATED", "Staff created: " + name + " (" + role + ")", "User", saved.getId());
        return saved;
    }

    @Transactional
    public void approveStudent(Long userId, User admin) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() != Role.STUDENT) throw new BadRequestException("User is not a student");
        user.setIsApproved(true);
        userRepository.save(user);
        notificationService.sendAccountApprovedNotification(user);
        activityLogService.log(admin, "STUDENT_APPROVED", "Approved student: " + user.getName(), "User", userId);
    }

    @Transactional
    public void toggleUserStatus(Long userId, User admin) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setIsActive(!user.getIsActive());
        userRepository.save(user);
        activityLogService.log(admin, "USER_TOGGLED",
            "User " + (user.getIsActive() ? "activated" : "deactivated") + ": " + user.getName(), "User", userId);
    }

    public List<User> getPendingStudents() {
        return userRepository.findByRoleAndIsApproved(Role.STUDENT, false);
    }

    public List<User> getAllUsers() { return userRepository.findAll(); }

    public List<User> getUsersByRole(Role role) { return userRepository.findByRole(role); }

    // ---- System Analytics ----

    public Map<String, Object> getSystemAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalStudents", userRepository.countActiveByRole(Role.STUDENT));
        analytics.put("totalFaculty", userRepository.countActiveByRole(Role.FACULTY));
        analytics.put("totalHODs", userRepository.countActiveByRole(Role.HOD));
        analytics.put("totalSchools", schoolRepository.count());
        analytics.put("totalDepartments", departmentRepository.count());
        analytics.put("totalSections", sectionRepository.count());
        analytics.put("totalTeams", teamRepository.count());
        analytics.put("totalProjects", projectRepository.count());
        analytics.put("approvedProjects",
            projectRepository.findByStatus(com.anurag.campussync.enums.ProjectStatus.APPROVED).size());
        analytics.put("pendingApprovals", getPendingStudents().size());
        return analytics;
    }

    @Transactional
    public void assignClassIncharge(Long sectionId, Long userId, User admin) {
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        User classIncharge = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (classIncharge.getRole() != Role.CLASS_INCHARGE)
            throw new BadRequestException("User is not a class incharge");
        section.setClassIncharge(classIncharge);
        sectionRepository.save(section);
        activityLogService.log(admin, "CI_ASSIGNED",
            "Class Incharge " + classIncharge.getName() + " assigned to section " + section.getName(), "Section", sectionId);
    }
}