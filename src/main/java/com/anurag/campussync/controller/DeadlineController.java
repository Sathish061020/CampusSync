package com.anurag.campussync.controller;

import com.anurag.campussync.dto.response.ApiResponse;
import com.anurag.campussync.entity.Deadline;
import com.anurag.campussync.entity.User;
import com.anurag.campussync.service.DeadlineService;
import com.anurag.campussync.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/deadlines")
public class DeadlineController {

    private final DeadlineService deadlineService;
    private final UserService userService;

    public DeadlineController(DeadlineService deadlineService, UserService userService) {
        this.deadlineService = deadlineService;
        this.userService = userService;
    }

    @PostMapping("/project/{projectId}")
    @PreAuthorize("hasAnyRole('FACULTY','HOD','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Deadline>> createDeadline(
            @PathVariable Long projectId, @RequestBody Map<String, String> body) {
        User user = userService.getCurrentUser();
        LocalDateTime dueDate = LocalDateTime.parse(body.get("dueDate"));
        Deadline deadline = deadlineService.createDeadline(projectId,
            body.get("title"), body.get("description"), dueDate, user);
        return ResponseEntity.ok(ApiResponse.success("Deadline created", deadline));
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('STUDENT','FACULTY')")
    public ResponseEntity<ApiResponse<Deadline>> markComplete(@PathVariable Long id) {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success("Marked complete", deadlineService.markCompleted(id, user)));
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<ApiResponse<List<Deadline>>> getProjectDeadlines(@PathVariable Long projectId) {
        return ResponseEntity.ok(ApiResponse.success(deadlineService.getProjectDeadlines(projectId)));
    }

    @GetMapping("/my/pending")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<List<Deadline>>> getMyPendingDeadlines() {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(deadlineService.getPendingDeadlinesForStudent(user.getId())));
    }
}