package com.anurag.campussync.service;
 
import com.anurag.campussync.entity.Notification;
import com.anurag.campussync.entity.User;
import com.anurag.campussync.enums.NotificationType;
import com.anurag.campussync.enums.Role;
import com.anurag.campussync.repository.NotificationRepository;
import com.anurag.campussync.repository.UserRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
 
import java.util.List;
 
@Service
public class NotificationService {
 
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
 
    public NotificationService(NotificationRepository notificationRepository,
                                UserRepository userRepository,
                                JavaMailSender mailSender) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.mailSender = mailSender;
    }
 
    @Transactional
    public Notification createNotification(User user, String title, String message,
                                            NotificationType type, String link) {
        Notification notification = Notification.builder()
            .user(user).title(title).message(message)
            .type(type).link(link).isRead(false)
            .build();
        return notificationRepository.save(notification);
    }
 
    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
 
    public Long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsRead(userId, false);
    }
 
    @Transactional
    public void markAllRead(Long userId) {
        notificationRepository.markAllAsReadByUserId(userId);
    }
 
    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setIsRead(true);
            notificationRepository.save(n);
        });
    }
 
    public void notifyAdminsNewStudentRegistration(User student) {
        List<User> admins = userRepository.findByRole(Role.SUPER_ADMIN);
        String title = "New Student Registration";
        String message = student.getName() + " (" + student.getEmail() + ") has registered and awaits approval.";
        for (User admin : admins) {
            createNotification(admin, title, message,
                NotificationType.ACCOUNT_APPROVED, "/admin/users");
        }
    }
 
    public void sendAccountApprovedNotification(User user) {
        createNotification(user, "Account Approved",
            "Your CampusSync account has been approved. You can now log in.",
            NotificationType.ACCOUNT_APPROVED, null);
        sendEmailAsync(user.getEmail(), "Account Approved - CampusSync",
            "Dear " + user.getName() + ",\n\nYour CampusSync account has been approved.\n\nLogin at: http://localhost:5500\n\nRegards,\nCampusSync Team");
    }
 
    public void notifyProjectStatusChange(User recipient, String projectTitle,
                                           String status, String remarks) {
        String title = "Project Status Updated: " + status;
        String message = "Your project '" + projectTitle + "' has been updated to "
            + status + (remarks != null ? ". Remarks: " + remarks : "");
        createNotification(recipient, title, message,
            NotificationType.PROJECT_APPROVED, "/student/project");
    }
 
    public void notifyMeetingScheduled(User recipient, String meetingTitle, String dateTime) {
        createNotification(recipient,
            "Meeting Scheduled: " + meetingTitle,
            "A meeting '" + meetingTitle + "' has been scheduled for " + dateTime,
            NotificationType.MEETING_SCHEDULED, "/meetings");
    }
 
    public void notifyDeadline(User user, String deadlineTitle, String dueDate) {
        createNotification(user,
            "Deadline Reminder: " + deadlineTitle,
            "Deadline '" + deadlineTitle + "' is due on " + dueDate,
            NotificationType.DEADLINE_ALERT, "/deadlines");
    }
 
    @Async
    public void sendEmailAsync(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
        } catch (Exception e) {
            // Email is best-effort, log and continue
        }
    }
}
