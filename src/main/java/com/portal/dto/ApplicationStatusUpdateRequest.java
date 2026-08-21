package com.portal.dto;

import com.portal.enums.ApplicationStatus;

public class ApplicationStatusUpdateRequest {
    private ApplicationStatus status;

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }
}