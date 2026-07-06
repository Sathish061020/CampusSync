package com.anurag.campussync.controller;
 
import com.anurag.campussync.dto.response.ApiResponse;
import com.anurag.campussync.entity.User;
import com.anurag.campussync.service.ActivityLogService;
import com.anurag.campussync.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
 
import java.util.Map;
 
@RestController
@RequestMapping("/users")
public class UserController {
 
    private final UserService userService;
    private final ActivityLogService activityLogService;
 
    public UserController(UserService userService, ActivityLogService activityLogService) {
        this.userService = userService;
        this.activityLogService = activityLogService;
    }
 
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<User>> getMe() {
        return ResponseEntity.ok(ApiResponse.success(userService.getCurrentUser()));
    }
 
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUserById(id)));
    }
 
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<User>> updateProfile(
            @RequestBody Map<String, String> updates) {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success("Profile updated",
            userService.updateProfile(user.getId(), updates)));
    }
 
    @PatchMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestBody Map<String, String> body) {
        User user = userService.getCurrentUser();
        userService.changePassword(user.getId(),
            body.get("currentPassword"), body.get("newPassword"));
        return ResponseEntity.ok(ApiResponse.success("Password changed", null));
    }
 
    @GetMapping("/me/activity")
    public ResponseEntity<ApiResponse<?>> getMyActivity(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(
            activityLogService.getUserActivity(user.getId(), page, size)));
    }
}