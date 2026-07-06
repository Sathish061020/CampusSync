package com.anurag.campussync.repository;

import com.anurag.campussync.entity.ProjectFile;
import com.anurag.campussync.enums.FileType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectFileRepository extends JpaRepository<ProjectFile, Long> {
    List<ProjectFile> findByProjectId(Long projectId);
    List<ProjectFile> findByProjectIdAndFileType(Long projectId, FileType fileType);
    List<ProjectFile> findByUploadedById(Long userId);
}