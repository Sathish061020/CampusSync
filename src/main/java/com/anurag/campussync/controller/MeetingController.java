package com.anurag.campussync.controller;

import com.anurag.campussync.dto.response.ApiResponse;
import com.anurag.campussync.entity.Meeting;
import com.anurag.campussync.entity.User;
import com.anurag.campussync.service.MeetingService;
import com.anurag.campussync.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/meetings")
public class MeetingController {

    private final MeetingService meetingService;
    private final UserService userService;

    public MeetingController(MeetingService meetingService, UserService userService) {
        this.meetingService = meetingService;
        this.userService = userService;
    }

    @PostMapping("/project/{projectId}")
    @PreAuthorize("hasAnyRole('FACULTY','HOD','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Meeting>> scheduleMeeting(
            @PathVariable Long projectId, @RequestBody Map<String, Object> body) {
        User user = userService.getCurrentUser();
        LocalDateTime meetingDate = LocalDateTime.parse((String) body.get("meetingDate"));
        Integer duration = body.get("durationMinutes") != null
            ? Integer.parseInt(body.get("durationMinutes").toString()) : null;
        Meeting meeting = meetingService.scheduleMeeting(projectId,
            (String) body.get("title"), (String) body.get("agenda"),
            meetingDate, duration, (String) body.get("location"),
            (String) body.get("meetingLink"), user);
        return ResponseEntity.ok(ApiResponse.success("Meeting scheduled", meeting));
    }

    @PatchMapping("/{id}/minutes")
    @PreAuthorize("hasAnyRole('FACULTY','HOD','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Meeting>> updateMinutes(
            @PathVariable Long id, @RequestBody Map<String, String> body) {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success("Minutes updated",
            meetingService.updateMeetingMinutes(id, body.get("minutes"), user)));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('FACULTY','HOD','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Meeting>> cancelMeeting(@PathVariable Long id) {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success("Meeting cancelled",
            meetingService.cancelMeeting(id, user)));
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<ApiResponse<List<Meeting>>> getProjectMeetings(@PathVariable Long projectId) {
        return ResponseEntity.ok(ApiResponse.success(meetingService.getProjectMeetings(projectId)));
    }

    @GetMapping("/upcoming/faculty/{facultyId}")
    @PreAuthorize("hasAnyRole('FACULTY','HOD','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<Meeting>>> getUpcomingFaculty(@PathVariable Long facultyId) {
        return ResponseEntity.ok(ApiResponse.success(meetingService.getUpcomingMeetingsForFaculty(facultyId)));
    }

    @GetMapping("/upcoming/student/{studentId}")
    @PreAuthorize("hasAnyRole('STUDENT','FACULTY','HOD','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<Meeting>>> getUpcomingStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.success(meetingService.getUpcomingMeetingsForStudent(studentId)));
    }
}
