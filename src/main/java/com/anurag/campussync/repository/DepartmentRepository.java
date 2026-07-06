package com.anurag.campussync.repository;

import com.anurag.campussync.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    List<Department> findBySchoolId(Long schoolId);
    boolean existsByNameAndSchoolId(String name, Long schoolId);

    @Query("SELECT COUNT(d) FROM Department d WHERE d.school.id = :schoolId AND d.isActive = true")
    Long countActiveBySchoolId(@Param("schoolId") Long schoolId);
}