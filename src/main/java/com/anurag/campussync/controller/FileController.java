package com.anurag.campussync.controller;
import com.anurag.campussync.dto.response.ApiResponse;
import com.anurag.campussync.entity.ProjectFile;
import com.anurag.campussync.entity.User;
import com.anurag.campussync.enums.FileType;
import com.anurag.campussync.service.FileStorageService;
import com.anurag.campussync.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/files")
public class FileController {

    @Value("${app.upload.dir}")
    private String uploadDir;

    private final FileStorageService fileStorageService;
    private final UserService userService;

    public FileController(FileStorageService fileStorageService, UserService userService) {
        this.fileStorageService = fileStorageService;
        this.userService = userService;
    }

    @PostMapping("/project/{projectId}")
    //@PreAuthorize("hasAnyRole('STUDENT','FACULTY')")
    public ResponseEntity<ApiResponse<ProjectFile>> uploadProjectFile(
            @PathVariable Long projectId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("fileType") FileType fileType,
            @RequestParam(value = "description", required = false) String description) {
        User user = userService.getCurrentUser();
        ProjectFile projectFile = fileStorageService.uploadProjectFile(projectId, file, fileType, description, user);
        return ResponseEntity.ok(ApiResponse.success("File uploaded", projectFile));
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<ApiResponse<List<ProjectFile>>> getProjectFiles(@PathVariable Long projectId) {
        return ResponseEntity.ok(ApiResponse.success(fileStorageService.getProjectFiles(projectId)));
    }

    @DeleteMapping("/{fileId}")
    @PreAuthorize("hasAnyRole('STUDENT','FACULTY','HOD','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteFile(@PathVariable Long fileId) {
        User user = userService.getCurrentUser();
        fileStorageService.deleteProjectFile(fileId, user);
        return ResponseEntity.ok(ApiResponse.success("File deleted", null));
    }

    @GetMapping("/download/{filePath:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filePath) {
        try {
            Path file = Paths.get(uploadDir).resolve(filePath);
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists()) return ResponseEntity.notFound().build();
            String contentType = "application/octet-stream";
            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    @GetMapping("/view/{filePath:.+}")
    public ResponseEntity<Resource> viewFile(
            @PathVariable String filePath) {

        try {

            Path file = Paths.get(uploadDir)
                .resolve(filePath);

            Resource resource =
                new UrlResource(file.toUri());

            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                .contentType(
                    MediaType.APPLICATION_OCTET_STREAM
                )
                .body(resource);

        } catch (Exception e) {

            return ResponseEntity.badRequest().build();
        }
    }
    @PostMapping("/profile-photo")
    public ResponseEntity<ApiResponse<String>> uploadProfilePhoto(@RequestParam("file") MultipartFile file) {
        User user = userService.getCurrentUser();
        String path = fileStorageService.uploadUserPhoto(user.getId(), file);
        return ResponseEntity.ok(ApiResponse.success("Photo uploaded", path));
    }

    @PostMapping("/resume")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<String>> uploadResume(@RequestParam("file") MultipartFile file) {
        User user = userService.getCurrentUser();
        String path = fileStorageService.uploadResume(user.getId(), file);
        return ResponseEntity.ok(ApiResponse.success("Resume uploaded", path));
    }
}