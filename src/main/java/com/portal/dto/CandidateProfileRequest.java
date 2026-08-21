package com.portal.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CandidateProfileRequest {
    private String phone;
    private String location;
    private String headline;
    private String skills;
    private Integer experienceYears;
    private String resumeUrl;

    // getters and setters
}