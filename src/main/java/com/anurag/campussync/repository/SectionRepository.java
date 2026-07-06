package com.anurag.campussync.repository;

import com.anurag.campussync.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SectionRepository extends JpaRepository<Section, Long> {
    List<Section> findByDepartmentId(Long departmentId);
    List<Section> findByClassInchargeId(Long classInchargeId);
    boolean existsByNameAndDepartmentId(String name, Long departmentId);
}