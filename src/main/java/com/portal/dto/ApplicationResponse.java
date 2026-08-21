package com.portal.dto;

import com.portal.entity.Application;
import com.portal.enums.ApplicationStatus;

import lombok.Getter;

import java.time.LocalDateTime;


@Getter
public class ApplicationResponse {

    private Long id;
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private String candidateName;
    private String candidateEmail;
    private String resumeUrl;
    private String coverLetter;
    private ApplicationStatus status;
    private LocalDateTime appliedAt;

    public ApplicationResponse(Application application) {
        this.id = application.getId();
        this.jobId = application.getJob().getId();
        this.jobTitle = application.getJob().getTitle();
        this.companyName = application.getJob().getCompany().getName();
        this.candidateName = application.getCandidate().getName();
        this.candidateEmail = application.getCandidate().getEmail();
        this.resumeUrl = application.getResumeUrl();
        this.coverLetter = application.getCoverLetter();
        this.status = application.getStatus();
        this.appliedAt = application.getAppliedAt();
    }

    // getters
}