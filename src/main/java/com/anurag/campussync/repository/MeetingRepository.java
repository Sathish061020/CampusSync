package com.anurag.campussync.repository;

import com.anurag.campussync.entity.Meeting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MeetingRepository extends JpaRepository<Meeting, Long> {
    List<Meeting> findByProjectId(Long projectId);
    List<Meeting> findByProjectIdAndStatus(Long projectId, String status);

    @Query("SELECT m FROM Meeting m WHERE m.project.facultyGuide.id = :facultyId AND m.meetingDate >= :now ORDER BY m.meetingDate ASC")
    List<Meeting> findUpcomingByFacultyId(@Param("facultyId") Long facultyId, @Param("now") LocalDateTime now);

    @Query("SELECT m FROM Meeting m JOIN m.project.team.members mem WHERE mem.user.id = :studentId AND m.meetingDate >= :now ORDER BY m.meetingDate ASC")
    List<Meeting> findUpcomingByStudentId(@Param("studentId") Long studentId, @Param("now") LocalDateTime now);
}