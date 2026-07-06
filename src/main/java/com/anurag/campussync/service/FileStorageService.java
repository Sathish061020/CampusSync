package com.anurag.campussync.service;
 
import com.anurag.campussync.entity.Project;
import com.anurag.campussync.entity.ProjectFile;
import com.anurag.campussync.entity.User;
import com.anurag.campussync.enums.FileType;
import com.anurag.campussync.exception.BadRequestException;
import com.anurag.campussync.exception.ResourceNotFoundException;
import com.anurag.campussync.repository.ProjectFileRepository;
import com.anurag.campussync.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
 
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
 
@Service
public class FileStorageService {
 
    @Value("${app.upload.dir}")
    private String uploadDir;
 
    @Value("${app.upload.allowed-extensions}")
    private String allowedExtensions;
 
    private final ProjectFileRepository projectFileRepository;
    private final ProjectRepository projectRepository;
 
    public FileStorageService(ProjectFileRepository projectFileRepository,
                               ProjectRepository projectRepository) {
        this.projectFileRepository = projectFileRepository;
        this.projectRepository = projectRepository;
    }
 
    @Transactional
    public ProjectFile uploadProjectFile(Long projectId, MultipartFile file,
                                          FileType fileType, String description,
                                          User uploader) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
 
        String originalName = file.getOriginalFilename();
        String extension = getExtension(originalName);
        validateExtension(extension);
 
        String storedName = UUID.randomUUID() + "." + extension;
        String subDir = "projects/" + projectId;
        Path uploadPath = Paths.get(uploadDir, subDir);
 
        try {
            Files.createDirectories(uploadPath);
            Files.copy(file.getInputStream(),
                uploadPath.resolve(storedName),
                StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BadRequestException("Failed to store file: " + e.getMessage());
        }
 
        ProjectFile projectFile = ProjectFile.builder()
            .originalName(originalName)
            .filePath(subDir + "/" + storedName)
            .contentType(file.getContentType())
            .fileSize(file.getSize())
            .fileType(fileType)
            .description(description)
            .project(project)
            .uploadedBy(uploader)
            .build();
        return projectFileRepository.save(projectFile);
    }
 
    public String uploadUserPhoto(Long userId, MultipartFile file) {
        String extension = getExtension(file.getOriginalFilename());
        if (!List.of("jpg","jpeg","png","webp").contains(extension.toLowerCase()))
            throw new BadRequestException("Only image files allowed for profile photos");
 
        String storedName = "user_" + userId + "_" + UUID.randomUUID() + "." + extension;
        Path uploadPath = Paths.get(uploadDir, "profiles");
        try {
            Files.createDirectories(uploadPath);
            Files.copy(file.getInputStream(),
                uploadPath.resolve(storedName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BadRequestException("Failed to store profile photo");
        }
        return "profiles/" + storedName;
    }
 
    public String uploadResume(Long userId, MultipartFile file) {
        String extension = getExtension(file.getOriginalFilename());
        if (!"pdf".equalsIgnoreCase(extension))
            throw new BadRequestException("Only PDF files are allowed for resume");
 
        String storedName = "resume_" + userId + "_" + UUID.randomUUID() + ".pdf";
        Path uploadPath = Paths.get(uploadDir, "resumes");
        try {
            Files.createDirectories(uploadPath);
            Files.copy(file.getInputStream(),
                uploadPath.resolve(storedName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BadRequestException("Failed to store resume");
        }
        return "resumes/" + storedName;
    }
 
    public List<ProjectFile> getProjectFiles(Long projectId) {
        return projectFileRepository.findByProjectId(projectId);
    }
 
    public void deleteProjectFile(Long fileId, User requester) {
        ProjectFile file = projectFileRepository.findById(fileId)
            .orElseThrow(() -> new ResourceNotFoundException("File not found"));
        try {
            Files.deleteIfExists(Paths.get(uploadDir, file.getFilePath()));
        } catch (IOException e) {
            // Log but continue
        }
        projectFileRepository.delete(file);
    }
 
    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }
 
    private void validateExtension(String extension) {
        List<String> allowed = Arrays.asList(allowedExtensions.split(","));
        if (!allowed.contains(extension.toLowerCase()))
            throw new BadRequestException(
                "File type not allowed. Allowed: " + allowedExtensions);
    }
}