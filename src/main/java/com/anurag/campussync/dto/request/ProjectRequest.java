package com.anurag.campussync.dto.request;

import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ProjectRequest {
    @NotBlank
    private String title;

    private String description;
    private String technology;
    private String domain;
    private LocalDate deadline;
    private Long facultyGuideId;
    private Integer progressPercentage;
}