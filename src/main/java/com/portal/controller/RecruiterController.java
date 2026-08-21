package com.portal.controller;

import com.portal.dto.ApplicationResponse;
import com.portal.dto.ApplicationStatusUpdateRequest;
import com.portal.dto.CompanyRequest;
import com.portal.dto.JobRequest;
import com.portal.entity.Application;
import com.portal.entity.Company;
import com.portal.entity.Job;
import com.portal.entity.User;
import com.portal.repository.CompanyRepository;
import com.portal.repository.JobRepository;
import com.portal.repository.UserRepository;
import com.portal.service.RecruiterService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.portal.repository.ApplicationRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/recruiter")
public class RecruiterController {
	
	private final ApplicationRepository applicationRepository;
	private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final RecruiterService recruiterService;

    public RecruiterController(
            CompanyRepository companyRepository,
            UserRepository userRepository,
            JobRepository jobRepository,
            ApplicationRepository applicationRepository,
            RecruiterService recruiterService
    ) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
		this.recruiterService = recruiterService;
    }

    @GetMapping("/company")
    public ResponseEntity<?> getCompany(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow();

        Company company = companyRepository.findByCreatedBy(user)
                .orElse(null);

        if (company == null) {
            return ResponseEntity.ok("Company profile not created yet");
        }

        return ResponseEntity.ok(company);
    }

    @PutMapping("/company")
    public ResponseEntity<?> updateCompany(
            Authentication authentication,
            @Valid @RequestBody CompanyRequest request
    ) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow();

        Company company = companyRepository.findByCreatedBy(user)
                .orElse(new Company());

        company.setCreatedBy(user);
        company.setName(request.getName());
        company.setDescription(request.getDescription());
        company.setWebsite(request.getWebsite());
        company.setLocation(request.getLocation());
        company.setLogoUrl(request.getLogoUrl());

        Company savedCompany = companyRepository.save(company);

        return ResponseEntity.ok(savedCompany);
    }
    
    @PostMapping("/jobs")
    public ResponseEntity<?> createJob(
            Authentication authentication,
            @RequestBody JobRequest request
    ) {
        return ResponseEntity.ok(
                recruiterService.createJob(authentication.getName(), request)
        );
    }

    @GetMapping("/jobs")
    public ResponseEntity<?> getMyJobs(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow();

        return ResponseEntity.ok(jobRepository.findByPostedBy(user));
    }
    
    @GetMapping("/jobs/{jobId}/applications")
    public ResponseEntity<?> getApplicants(
            Authentication authentication,
            @PathVariable Long jobId
    ) {
        return ResponseEntity.ok(
                recruiterService.getApplicants(authentication.getName(), jobId)
        );
    }

   @PatchMapping("/applications/{applicationId}/status")
public ResponseEntity<?> updateApplicationStatus(
        Authentication authentication,
        @PathVariable Long applicationId,
        @RequestBody ApplicationStatusUpdateRequest request
) {
    return ResponseEntity.ok(
            recruiterService.updateApplicationStatus(
                    authentication.getName(),
                    applicationId,
                    request
            )
    );
}
    
    
    @PutMapping("/jobs/{jobId}")
    public ResponseEntity<?> updateJob(
            Authentication authentication,
            @PathVariable Long jobId,
            @RequestBody JobRequest request
    ) {
        return ResponseEntity.ok(
                recruiterService.updateJob(authentication.getName(), jobId, request)
        );
    }

    @DeleteMapping("/jobs/{jobId}")
    public ResponseEntity<?> deleteJob(
            Authentication authentication,
            @PathVariable Long jobId
    ) {
        return ResponseEntity.ok(
                recruiterService.closeJob(authentication.getName(), jobId)
        );
    }
    
    @GetMapping("/applications/{applicationId}/resume")
    public ResponseEntity<?> downloadApplicantResume(
            Authentication authentication,
            @PathVariable Long applicationId
    ) throws Exception {
        User recruiter = userRepository.findByEmail(authentication.getName())
                .orElseThrow();

        Application application = applicationRepository.findById(applicationId)
                .orElse(null);

        if (application == null) {
            return ResponseEntity.notFound().build();
        }

        Job job = application.getJob();

        if (!job.getPostedBy().getId().equals(recruiter.getId())) {
            return ResponseEntity.status(403).body("You can view resumes only for your own jobs");
        }

        String resumeUrl = application.getResumeUrl();

        if (resumeUrl == null || resumeUrl.isBlank()) {
            return ResponseEntity.notFound().build();
        }

        Path filePath = Paths.get(resumeUrl);

        if (!Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        byte[] fileBytes = Files.readAllBytes(filePath);

        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "inline; filename=resume.pdf")
                .body(fileBytes);
    }
    
    
    
    
}