package com.anurag.campussync.repository;

import com.anurag.campussync.entity.Project;
import com.anurag.campussync.enums.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    Optional<Project> findByTeamId(Long teamId);
    List<Project> findByFacultyGuideId(Long facultyGuideId);
    List<Project> findByStatus(ProjectStatus status);
    List<Project> findByFacultyGuideIdAndStatus(Long facultyGuideId, ProjectStatus status);

    @Query("SELECT p FROM Project p WHERE p.team.section.id = :sectionId")
    List<Project> findBySectionId(@Param("sectionId") Long sectionId);

    @Query("SELECT p FROM Project p WHERE p.team.section.department.id = :deptId")
    List<Project> findByDepartmentId(@Param("deptId") Long deptId);

    @Query("SELECT p FROM Project p WHERE p.team.section.department.school.id = :schoolId")
    List<Project> findBySchoolId(@Param("schoolId") Long schoolId);

    @Query("SELECT COUNT(p) FROM Project p WHERE p.status = :status AND p.team.section.department.id = :deptId")
    Long countByStatusAndDepartmentId(@Param("status") ProjectStatus status, @Param("deptId") Long deptId);

    @Query("SELECT AVG(p.progressPercentage) FROM Project p WHERE p.team.section.department.id = :deptId")
    Double avgProgressByDepartmentId(@Param("deptId") Long deptId);

    @Query("SELECT p FROM Project p WHERE p.facultyGuide.id = :facultyId AND p.status IN ('SUBMITTED','UNDER_REVIEW')")
    List<Project> findPendingReviewByFacultyId(@Param("facultyId") Long facultyId);
}