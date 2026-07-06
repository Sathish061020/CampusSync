package com.anurag.campussync.repository;

import com.anurag.campussync.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
    Optional<Team> findByInviteCode(String inviteCode);
    List<Team> findBySectionId(Long sectionId);
    List<Team> findByFacultyGuideId(Long facultyGuideId);
    List<Team> findByLeaderId(Long leaderId);

    @Query("SELECT t FROM Team t JOIN t.members m WHERE m.user.id = :userId AND m.status = 'ACTIVE'")
    List<Team> findTeamsByMemberId(@Param("userId") Long userId);

    @Query("SELECT COUNT(t) FROM Team t WHERE t.section.id = :sectionId")
    Long countBySectionId(@Param("sectionId") Long sectionId);

    @Query("SELECT t FROM Team t WHERE t.section.department.id = :deptId")
    List<Team> findByDepartmentId(@Param("deptId") Long deptId);
}