package com.anurag.campussync.controller;

import com.anurag.campussync.dto.request.ProjectRequest;
import com.anurag.campussync.dto.response.ApiResponse;
import com.anurag.campussync.entity.Project;
import com.anurag.campussync.entity.User;
import com.anurag.campussync.service.ProjectService;
import com.anurag.campussync.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final UserService userService;

    public ProjectController(ProjectService projectService, UserService userService) {
        this.projectService = projectService;
        this.userService = userService;
    }

    @PostMapping("/team/{teamId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<Project>> createProject(
            @PathVariable Long teamId, @Valid @RequestBody ProjectRequest request) {
        User user = userService.getCurrentUser();
        Project project = projectService.createProject(teamId, request, user);
        return ResponseEntity.ok(ApiResponse.success("Project created", project));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Project>> getProject(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(projectService.getProjectById(id)));
    }

    @GetMapping("/team/{teamId}")
    public ResponseEntity<ApiResponse<Project>> getProjectByTeam(@PathVariable Long teamId) {
        return ResponseEntity.ok(ApiResponse.success(projectService.getProjectByTeamId(teamId)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT','FACULTY')")
    public ResponseEntity<ApiResponse<Project>> updateProject(
            @PathVariable Long id, @Valid @RequestBody ProjectRequest request) {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success("Project updated", projectService.updateProject(id, request, user)));
    }

    @PatchMapping("/{id}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<Project>> submitProject(@PathVariable Long id) {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success("Project submitted for review", projectService.submitProject(id, user)));
    }

    @PatchMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('FACULTY','HOD','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Project>> reviewProject(
            @PathVariable Long id, @RequestBody Map<String, String> body) {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success("Project reviewed",
            projectService.reviewProject(id, body.get("action"), body.get("remarks"), user)));
    }

    @PatchMapping("/{id}/progress")
    @PreAuthorize("hasAnyRole('STUDENT','FACULTY')")
    public ResponseEntity<ApiResponse<Project>> updateProgress(
            @PathVariable Long id, @RequestBody Map<String, Integer> body) {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success("Progress updated",
            projectService.updateProgress(id, body.get("progress"), user)));
    }

    @GetMapping("/faculty/{facultyId}")
    @PreAuthorize("hasAnyRole('FACULTY','HOD','SCHOOL_DEAN','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<Project>>> getByFaculty(@PathVariable Long facultyId) {
        return ResponseEntity.ok(ApiResponse.success(projectService.getProjectsByFaculty(facultyId)));
    }

    @GetMapping("/faculty/{facultyId}/pending")
    @PreAuthorize("hasAnyRole('FACULTY','HOD','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<Project>>> getPendingReviews(@PathVariable Long facultyId) {
        return ResponseEntity.ok(ApiResponse.success(projectService.getPendingReviewsByFaculty(facultyId)));
    }

    @GetMapping("/section/{sectionId}")
    @PreAuthorize("hasAnyRole('CLASS_INCHARGE','HOD','SCHOOL_DEAN','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<Project>>> getBySection(@PathVariable Long sectionId) {
        return ResponseEntity.ok(ApiResponse.success(projectService.getProjectsBySection(sectionId)));
    }

    @GetMapping("/department/{deptId}")
    @PreAuthorize("hasAnyRole('HOD','SCHOOL_DEAN','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<Project>>> getByDepartment(@PathVariable Long deptId) {
        return ResponseEntity.ok(ApiResponse.success(projectService.getProjectsByDepartment(deptId)));
    }

    @GetMapping("/department/{deptId}/analytics")
    @PreAuthorize("hasAnyRole('HOD','SCHOOL_DEAN','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDeptAnalytics(@PathVariable Long deptId) {
        return ResponseEntity.ok(ApiResponse.success(projectService.getDepartmentAnalytics(deptId)));
    }
}