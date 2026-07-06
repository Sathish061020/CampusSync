package com.anurag.campussync.service;

import com.anurag.campussync.entity.ActivityLog;
import com.anurag.campussync.entity.User;
import com.anurag.campussync.repository.ActivityLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    @Async
    public void log(User user, String action, String details, String entityType, Long entityId) {
        ActivityLog log = ActivityLog.builder()
            .user(user)
            .action(action)
            .details(details)
            .entityType(entityType)
            .entityId(entityId)
            .build();
        activityLogRepository.save(log);
    }

    public Page<ActivityLog> getUserActivity(Long userId, int page, int size) {
        return activityLogRepository.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size));
    }

    public Page<ActivityLog> getAllActivity(int page, int size) {
        return activityLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size));
    }
}