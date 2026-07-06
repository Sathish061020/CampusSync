package com.anurag.campussync.controller;

import com.anurag.campussync.dto.response.ApiResponse;
import com.anurag.campussync.entity.Department;
import com.anurag.campussync.entity.School;
import com.anurag.campussync.entity.Section;
import com.anurag.campussync.repository.DepartmentRepository;
import com.anurag.campussync.repository.SchoolRepository;
import com.anurag.campussync.repository.SectionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
public class PublicController {

    private final SchoolRepository schoolRepository;
    private final DepartmentRepository departmentRepository;
    private final SectionRepository sectionRepository;

    public PublicController(SchoolRepository schoolRepository,
                             DepartmentRepository departmentRepository,
                             SectionRepository sectionRepository) {
        this.schoolRepository = schoolRepository;
        this.departmentRepository = departmentRepository;
        this.sectionRepository = sectionRepository;
    }

    @GetMapping("/schools/public")
    public ResponseEntity<ApiResponse<List<School>>> getPublicSchools() {
        return ResponseEntity.ok(ApiResponse.success(schoolRepository.findAll()));
    }

    @GetMapping("/departments/public/{schoolId}")
    public ResponseEntity<ApiResponse<List<Department>>> getPublicDepartments(@PathVariable Long schoolId) {
        return ResponseEntity.ok(ApiResponse.success(departmentRepository.findBySchoolId(schoolId)));
    }

    @GetMapping("/sections/public/{deptId}")
    public ResponseEntity<ApiResponse<List<Section>>> getPublicSections(@PathVariable Long deptId) {
        return ResponseEntity.ok(ApiResponse.success(sectionRepository.findByDepartmentId(deptId)));
    }
}
