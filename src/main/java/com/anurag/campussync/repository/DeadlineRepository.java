package com.anurag.campussync.repository;

import com.anurag.campussync.entity.Deadline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DeadlineRepository extends JpaRepository<Deadline, Long> {
    List<Deadline> findByProjectId(Long projectId);
    List<Deadline> findByProjectIdAndIsCompleted(Long projectId, Boolean isCompleted);

    @Query("SELECT d FROM Deadline d WHERE d.project.team.section.id = :sectionId AND d.dueDate BETWEEN :start AND :end")
    List<Deadline> findBySectionIdAndDateRange(@Param("sectionId") Long sectionId,
                                                @Param("start") LocalDateTime start,
                                                @Param("end") LocalDateTime end);

    @Query("SELECT d FROM Deadline d JOIN d.project.team.members mem WHERE mem.user.id = :userId AND d.isCompleted = false ORDER BY d.dueDate ASC")
    List<Deadline> findPendingByStudentId(@Param("userId") Long userId);
}