package com.portal.dto;

import com.portal.entity.Job;
import com.portal.enums.EmploymentType;
import com.portal.enums.JobStatus;

import lombok.Getter;

import java.time.LocalDateTime;
@Getter
public class JobResponse {

    private Long id;
    private String title;
    private String description;
    private String location;
    private EmploymentType employmentType;
    private Integer experienceMin;
    private Integer experienceMax;
    private Double salaryMin;
    private Double salaryMax;
    private String skills;
    private JobStatus status;
    private String companyName;
    private LocalDateTime createdAt;

    public JobResponse(Job job) {
        this.id = job.getId();
        this.title = job.getTitle();
        this.description = job.getDescription();
        this.location = job.getLocation();
        this.employmentType = job.getEmploymentType();
        this.experienceMin = job.getExperienceMin();
        this.experienceMax = job.getExperienceMax();
        this.salaryMin = job.getSalaryMin();
        this.salaryMax = job.getSalaryMax();
        this.skills = job.getSkills();
        this.status = job.getStatus();
        this.companyName = job.getCompany().getName();
        this.createdAt = job.getCreatedAt();
    }

    // getters
}