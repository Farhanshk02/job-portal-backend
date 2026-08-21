package com.portal.dto;

import com.portal.enums.EmploymentType;
import com.portal.enums.JobStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JobRequest {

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

    // getters and setters
}