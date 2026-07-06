
package com.anurag.campussync.controller;

import com.anurag.campussync.dto.response.ApiResponse;
import com.anurag.campussync.entity.*;
import com.anurag.campussync.enums.Role;
import com.anurag.campussync.service.ActivityLogService;
import com.anurag.campussync.service.AdminService;
import com.anurag.campussync.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final ActivityLogService activityLogService;

    public AdminController(AdminService adminService, UserService userService,
                           ActivityLogService activityLogService) {
        this.adminService = adminService;
        this.userService = userService;
        this.activityLogService = activityLogService;
    }

    // ---- Schools ----

    @PostMapping("/schools")
    public ResponseEntity<ApiResponse<School>> createSchool(@RequestBody Map<String, String> body) {
        User admin = userService.getCurrentUser();
        School school = adminService.createSchool(body.get("name"), body.get("code"), body.get("description"), admin);
        return ResponseEntity.ok(ApiResponse.success("School created", school));
    }

    @GetMapping("/schools")
    public ResponseEntity<ApiResponse<List<School>>> getAllSchools() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllSchools()));
    }

    @PutMapping("/schools/{id}")
    public ResponseEntity<ApiResponse<School>> updateSchool(@PathVariable Long id, @RequestBody Map<String, String> body) {
        School school = adminService.updateSchool(id, body.get("name"), body.get("code"), body.get("description"));
        return ResponseEntity.ok(ApiResponse.success("School updated", school));
    }

    // ---- Departments ----
    
    @PostMapping("/schools/{schoolId}/departments")
    public ResponseEntity<ApiResponse<Department>> createDepartment(
            @PathVariable Long schoolId, @RequestBody Map<String, String> body) {
        User admin = userService.getCurrentUser();
        Department dept = adminService.createDepartment(schoolId, body.get("name"),
            body.get("code"), body.get("description"), admin);
        return ResponseEntity.ok(ApiResponse.success("Department created", dept));
    }
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_DEAN')")
    @GetMapping("/schools/{schoolId}/departments")
    public ResponseEntity<ApiResponse<List<Department>>> getDepartments(@PathVariable Long schoolId) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getDepartmentsBySchool(schoolId)));
    }

    // ---- Sections ----

    @PostMapping("/departments/{deptId}/sections")
    public ResponseEntity<ApiResponse<Section>> createSection(
            @PathVariable Long deptId, @RequestBody Map<String, Object> body) {
        User admin = userService.getCurrentUser();
        Section section = adminService.createSection(deptId,
            (String) body.get("name"), (String) body.get("academicYear"),
            (Integer) body.get("maxTeamSize"), (Integer) body.get("minTeamSize"), admin);
        return ResponseEntity.ok(ApiResponse.success("Section created", section));
    }

    @PutMapping("/sections/{sectionId}/assign-incharge")
    public ResponseEntity<ApiResponse<Void>> assignClassIncharge(
            @PathVariable Long sectionId, @RequestBody Map<String, Long> body) {
        User admin = userService.getCurrentUser();
        adminService.assignClassIncharge(sectionId, body.get("userId"), admin);
        return ResponseEntity.ok(ApiResponse.success("Class incharge assigned", null));
    }

    // ---- Staff ----

    @PostMapping("/staff")
    public ResponseEntity<ApiResponse<User>> createStaff(@RequestBody Map<String, Object> body) {
        User admin = userService.getCurrentUser();
        Role role = Role.valueOf((String) body.get("role"));
        Long schoolId = body.get("schoolId") != null ? Long.parseLong(body.get("schoolId").toString()) : null;
        Long deptId = body.get("departmentId") != null ? Long.parseLong(body.get("departmentId").toString()) : null;
        User staff = adminService.createStaff(
            (String) body.get("name"), (String) body.get("email"),
            (String) body.get("password"), role, schoolId, deptId,
            (String) body.get("facultyId"), (String) body.get("designation"), admin);
        return ResponseEntity.ok(ApiResponse.success("Staff created successfully", staff));
    }
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_DEAN','HOD')")
    @GetMapping("/staff")
    public ResponseEntity<ApiResponse<List<User>>> getStaffByRole(@RequestParam Role role) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getUsersByRole(role)));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllUsers()));
    }

    @PatchMapping("/users/{userId}/toggle-status")
    public ResponseEntity<ApiResponse<Void>> toggleUserStatus(@PathVariable Long userId) {
        adminService.toggleUserStatus(userId, userService.getCurrentUser());
        return ResponseEntity.ok(ApiResponse.success("User status updated", null));
    }

    // ---- Student Approvals ----

    @GetMapping("/students/pending")
    public ResponseEntity<ApiResponse<List<User>>> getPendingStudents() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getPendingStudents()));
    }

    @PatchMapping("/students/{userId}/approve")
    public ResponseEntity<ApiResponse<Void>> approveStudent(@PathVariable Long userId) {
        adminService.approveStudent(userId, userService.getCurrentUser());
        return ResponseEntity.ok(ApiResponse.success("Student approved", null));
    }

    // ---- Analytics ----

    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAnalytics() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getSystemAnalytics()));
    }

    @GetMapping("/activity-logs")
    public ResponseEntity<ApiResponse<Page<ActivityLog>>> getActivityLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(ApiResponse.success(activityLogService.getAllActivity(page, size)));
    }
}

