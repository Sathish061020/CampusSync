package com.anurag.campussync.service;
 
import com.anurag.campussync.dto.request.ProjectRequest;
import com.anurag.campussync.entity.*;
import com.anurag.campussync.enums.NotificationType;
import com.anurag.campussync.enums.ProjectStatus;
import com.anurag.campussync.exception.BadRequestException;
import com.anurag.campussync.exception.ResourceNotFoundException;
import com.anurag.campussync.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
 
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
 
@Service
public class ProjectService {
 
    private final ProjectRepository projectRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;
    private final NotificationService notificationService;
 
    public ProjectService(ProjectRepository projectRepository,
                          TeamRepository teamRepository,
                          UserRepository userRepository,
                          ActivityLogService activityLogService,
                          NotificationService notificationService) {
        this.projectRepository = projectRepository;
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
        this.activityLogService = activityLogService;
        this.notificationService = notificationService;
    }
 
    @Transactional
    public Project createProject(Long teamId, ProjectRequest request, User creator) {
        Team team = teamRepository.findById(teamId)
            .orElseThrow(() -> new ResourceNotFoundException("Team not found"));
        if (projectRepository.findByTeamId(teamId).isPresent())
            throw new BadRequestException("This team already has a project");
 
        User facultyGuide = team.getFacultyGuide();
        if (request.getFacultyGuideId() != null) {
            facultyGuide = userRepository.findById(request.getFacultyGuideId())
                .orElseThrow(() -> new ResourceNotFoundException("Faculty guide not found"));
        }
 
        Project project = Project.builder()
            .title(request.getTitle())
            .description(request.getDescription())
            .technology(request.getTechnology())
            .domain(request.getDomain())
            .deadline(request.getDeadline())
            .facultyGuide(facultyGuide)
            .team(team)
            .status(ProjectStatus.DRAFT)
            .progressPercentage(0)
            .build();
        Project saved = projectRepository.save(project);
        activityLogService.log(creator, "PROJECT_CREATED",
            "Project created: " + request.getTitle(), "Project", saved.getId());
        return saved;
    }
 
    public Project getProjectById(Long id) {
        return projectRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }
 
    public Project getProjectByTeamId(Long teamId) {
        return projectRepository.findByTeamId(teamId)
            .orElseThrow(() -> new ResourceNotFoundException("No project found for this team"));
    }
 
    @Transactional
    public Project updateProject(Long id, ProjectRequest request, User updater) {
        Project project = getProjectById(id);
        if (project.getStatus() == ProjectStatus.APPROVED)
            throw new BadRequestException("Cannot edit an approved project");
        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setTechnology(request.getTechnology());
        project.setDomain(request.getDomain());
        project.setDeadline(request.getDeadline());
        if (request.getProgressPercentage() != null)
            project.setProgressPercentage(request.getProgressPercentage());
        activityLogService.log(updater, "PROJECT_UPDATED",
            "Project updated: " + project.getTitle(), "Project", id);
        return projectRepository.save(project);
    }
 
    @Transactional
    public Project submitProject(Long id, User submitter) {
        Project project = getProjectById(id);
        if (project.getStatus() != ProjectStatus.DRAFT
                && project.getStatus() != ProjectStatus.REVISION_REQUESTED)
            throw new BadRequestException("Project cannot be submitted in its current state");
        project.setStatus(ProjectStatus.SUBMITTED);
        project.setSubmittedAt(LocalDateTime.now());
        Project saved = projectRepository.save(project);
        if (project.getFacultyGuide() != null) {
            notificationService.createNotification(
                project.getFacultyGuide(),
                "Project Submitted for Review",
                "Team '" + project.getTeam().getName() + "' submitted '"
                    + project.getTitle() + "' for review.",
                NotificationType.REVIEW_REQUESTED,
                "/faculty/projects/" + id);
        }
        activityLogService.log(submitter, "PROJECT_SUBMITTED",
            "Project submitted: " + project.getTitle(), "Project", id);
        return saved;
    }
 
    @Transactional
    public Project reviewProject(Long id, String action, String remarks, User reviewer) {
        Project project = getProjectById(id);
        switch (action.toUpperCase()) {
            case "APPROVE"          -> { project.setStatus(ProjectStatus.APPROVED);
                                         project.setApprovedAt(LocalDateTime.now()); }
            case "REJECT"           -> project.setStatus(ProjectStatus.REJECTED);
            case "REQUEST_REVISION" -> project.setStatus(ProjectStatus.REVISION_REQUESTED);
            case "COMPLETE"         -> project.setStatus(ProjectStatus.COMPLETED);
            default -> throw new BadRequestException("Invalid action: " + action);
        }
        if (remarks != null) project.setRemarks(remarks);
        Project saved = projectRepository.save(project);
        project.getTeam().getMembers().forEach(member ->
            notificationService.notifyProjectStatusChange(
                member.getUser(), project.getTitle(),
                project.getStatus().name(), remarks));
        activityLogService.log(reviewer, "PROJECT_" + action.toUpperCase(),
            "Project " + action + ": " + project.getTitle(), "Project", id);
        return saved;
    }
 
    @Transactional
    public Project updateProgress(Long id, Integer progress, User updater) {
        Project project = getProjectById(id);
        if (progress < 0 || progress > 100)
            throw new BadRequestException("Progress must be between 0 and 100");
        project.setProgressPercentage(progress);
        return projectRepository.save(project);
    }
 
    public List<Project> getProjectsByFaculty(Long facultyId) {
        return projectRepository.findByFacultyGuideId(facultyId);
    }
 
    public List<Project> getProjectsBySection(Long sectionId) {
        return projectRepository.findBySectionId(sectionId);
    }
 
    public List<Project> getProjectsByDepartment(Long deptId) {
        return projectRepository.findByDepartmentId(deptId);
    }
 
    public List<Project> getPendingReviewsByFaculty(Long facultyId) {
        return projectRepository.findPendingReviewByFacultyId(facultyId);
    }
 
    public Map<String, Object> getDepartmentAnalytics(Long deptId) {
        long total = projectRepository.findByDepartmentId(deptId).size();
        long approved = projectRepository.countByStatusAndDepartmentId(
            ProjectStatus.APPROVED, deptId);
        long submitted = projectRepository.countByStatusAndDepartmentId(
            ProjectStatus.SUBMITTED, deptId);
        long rejected = projectRepository.countByStatusAndDepartmentId(
            ProjectStatus.REJECTED, deptId);
        Double avgProgress = projectRepository.avgProgressByDepartmentId(deptId);
        return Map.of(
            "total", total, "approved", approved,
            "submitted", submitted, "rejected", rejected,
            "avgProgress", avgProgress != null ? Math.round(avgProgress) : 0);
    }
}