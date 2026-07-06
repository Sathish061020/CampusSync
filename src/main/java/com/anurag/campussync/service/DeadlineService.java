package com.anurag.campussync.service;
 
import com.anurag.campussync.entity.Deadline;
import com.anurag.campussync.entity.Project;
import com.anurag.campussync.entity.User;
import com.anurag.campussync.exception.ResourceNotFoundException;
import com.anurag.campussync.repository.DeadlineRepository;
import com.anurag.campussync.repository.ProjectRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
 
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
 
@Service
public class DeadlineService {
 
    private final DeadlineRepository deadlineRepository;
    private final ProjectRepository projectRepository;
    private final NotificationService notificationService;
 
    public DeadlineService(DeadlineRepository deadlineRepository,
                            ProjectRepository projectRepository,
                            NotificationService notificationService) {
        this.deadlineRepository = deadlineRepository;
        this.projectRepository = projectRepository;
        this.notificationService = notificationService;
    }
 
    @Transactional
    public Deadline createDeadline(Long projectId, String title, String description,
                                    LocalDateTime dueDate, User creator) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        Deadline deadline = Deadline.builder()
            .title(title).description(description).dueDate(dueDate)
            .project(project).createdBy(creator).isCompleted(false)
            .build();
        Deadline saved = deadlineRepository.save(deadline);
        String dateStr = dueDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"));
        project.getTeam().getMembers().forEach(member ->
            notificationService.notifyDeadline(member.getUser(), title, dateStr));
        return saved;
    }
 
    @Transactional
    public Deadline markCompleted(Long deadlineId, User user) {
        Deadline deadline = deadlineRepository.findById(deadlineId)
            .orElseThrow(() -> new ResourceNotFoundException("Deadline not found"));
        deadline.setIsCompleted(true);
        deadline.setCompletedAt(LocalDateTime.now());
        return deadlineRepository.save(deadline);
    }
 
    public List<Deadline> getProjectDeadlines(Long projectId) {
        return deadlineRepository.findByProjectId(projectId);
    }
 
    public List<Deadline> getPendingDeadlinesForStudent(Long userId) {
        return deadlineRepository.findPendingByStudentId(userId);
    }
 
    // Runs daily at 8 AM — remind about deadlines within 24 hours
    @Scheduled(cron = "0 0 8 * * *")
    public void sendDeadlineReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = now.plusHours(24);
        deadlineRepository.findAll().stream()
            .filter(d -> !d.getIsCompleted()
                && d.getDueDate().isAfter(now)
                && d.getDueDate().isBefore(tomorrow))
            .forEach(d -> {
                String dateStr = d.getDueDate()
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"));
                d.getProject().getTeam().getMembers().forEach(member ->
                    notificationService.notifyDeadline(
                        member.getUser(), d.getTitle(), dateStr));
            });
    }
}