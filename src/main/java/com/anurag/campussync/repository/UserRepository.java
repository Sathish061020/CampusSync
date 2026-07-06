package com.anurag.campussync.repository;

import com.anurag.campussync.entity.User;
import com.anurag.campussync.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRollNumber(String rollNumber);

    List<User> findByRole(Role role);

    List<User> findByRoleAndIsApproved(Role role, Boolean isApproved);

    List<User> findByDepartmentId(Long departmentId);

    List<User> findBySectionId(Long sectionId);

    List<User> findBySchoolId(Long schoolId);

    List<User> findByDepartmentIdAndRole(Long departmentId, Role role);

    @Query("SELECT u FROM User u WHERE u.role = :role AND u.school.id = :schoolId")
    List<User> findByRoleAndSchoolId(@Param("role") Role role, @Param("schoolId") Long schoolId);

    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role AND u.isApproved = true")
    Long countActiveByRole(@Param("role") Role role);

    @Query("SELECT u FROM User u WHERE u.oauthProvider = :provider AND u.oauthId = :oauthId")
    Optional<User> findByOauthProviderAndOauthId(@Param("provider") String provider, @Param("oauthId") String oauthId);

    @Query("SELECT u FROM User u WHERE u.section.id = :sectionId AND u.role = 'STUDENT' AND u.isApproved = true")
    List<User> findApprovedStudentsBySectionId(@Param("sectionId") Long sectionId);
}