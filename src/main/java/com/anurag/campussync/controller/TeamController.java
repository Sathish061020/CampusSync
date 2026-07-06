package com.anurag.campussync.controller;

import com.anurag.campussync.dto.request.TeamRequest;
import com.anurag.campussync.dto.response.ApiResponse;
import com.anurag.campussync.entity.Team;
import com.anurag.campussync.entity.User;
import com.anurag.campussync.service.TeamService;
import com.anurag.campussync.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/teams")
public class TeamController {

    private final TeamService teamService;
    private final UserService userService;

    public TeamController(TeamService teamService, UserService userService) {
        this.teamService = teamService;
        this.userService = userService;
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<Team>> createTeam(@Valid @RequestBody TeamRequest request) {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success("Team created", teamService.createTeam(request, user)));
    }

    @PostMapping("/join")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<Team>> joinTeam(@RequestBody Map<String, String> body) {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success("Joined team", teamService.joinTeam(body.get("inviteCode"), user)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Team>> getTeam(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(teamService.getTeamById(id)));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<List<Team>>> getMyTeams() {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(teamService.getTeamsByMember(user.getId())));
    }

    @GetMapping("/section/{sectionId}")
    @PreAuthorize("hasAnyRole('CLASS_INCHARGE','HOD','SCHOOL_DEAN','SUPER_ADMIN','FACULTY')")
    public ResponseEntity<ApiResponse<List<Team>>> getBySection(@PathVariable Long sectionId) {
        return ResponseEntity.ok(ApiResponse.success(teamService.getTeamsBySection(sectionId)));
    }

    @GetMapping("/faculty/{facultyId}")
    @PreAuthorize("hasAnyRole('FACULTY','HOD','SCHOOL_DEAN','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<Team>>> getByFaculty(@PathVariable Long facultyId) {
        return ResponseEntity.ok(ApiResponse.success(teamService.getTeamsByFaculty(facultyId)));
    }

    @PatchMapping("/{teamId}/assign-guide")
    @PreAuthorize("hasAnyRole('HOD','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> assignGuide(
            @PathVariable Long teamId, @RequestBody Map<String, Long> body) {
        User user = userService.getCurrentUser();
        teamService.assignFacultyGuide(teamId, body.get("facultyId"), user);
        return ResponseEntity.ok(ApiResponse.success("Faculty guide assigned", null));
    }

    @DeleteMapping("/{teamId}/members/{userId}")
    @PreAuthorize("hasAnyRole('STUDENT','FACULTY','HOD','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> removeMember(
            @PathVariable Long teamId, @PathVariable Long userId) {
        User user = userService.getCurrentUser();
        teamService.removeMember(teamId, userId, user);
        return ResponseEntity.ok(ApiResponse.success("Member removed", null));
    }
}