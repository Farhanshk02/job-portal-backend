package com.portal.controller;

import com.portal.dto.CandidateProfileRequest;
import com.portal.entity.CandidateProfile;
import com.portal.entity.User;
import com.portal.repository.ApplicationRepository;
import com.portal.repository.CandidateProfileRepository;
import com.portal.repository.JobRepository;
import com.portal.repository.UserRepository;
import com.portal.service.CandidateService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.portal.dto.ApplicationRequest;
import com.portal.dto.ApplicationResponse;
import com.portal.entity.Application;
import com.portal.entity.Job;
import com.portal.enums.ApplicationStatus;
import com.portal.enums.JobStatus;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/candidate")
public class CandidateController {
	
    private final CandidateProfileRepository candidateProfileRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final CandidateService candidateService;
    @Value("${app.upload.resume-dir}")
    private String resumeDir;

    public CandidateController(
            CandidateProfileRepository candidateProfileRepository,
            UserRepository userRepository,
            JobRepository jobRepository,
            ApplicationRepository applicationRepository,
            CandidateService candidateService
            
    ) {
        this.candidateProfileRepository = candidateProfileRepository;
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.candidateService=candidateService;
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow();

        CandidateProfile profile = candidateProfileRepository.findByUser(user)
                .orElse(null);

        if (profile == null) {
            return ResponseEntity.ok("Profile not created yet");
        }

        return ResponseEntity.ok(profile);
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(
            Authentication authentication,
            @Valid @RequestBody CandidateProfileRequest request
    ) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow();

        CandidateProfile profile = candidateProfileRepository.findByUser(user)
                .orElse(new CandidateProfile());

        profile.setUser(user);
        profile.setPhone(request.getPhone());
        profile.setLocation(request.getLocation());
        profile.setHeadline(request.getHeadline());
        profile.setSkills(request.getSkills());
        profile.setExperienceYears(request.getExperienceYears());
        profile.setResumeUrl(request.getResumeUrl());

        CandidateProfile savedProfile = candidateProfileRepository.save(profile);

        return ResponseEntity.ok(savedProfile);
    }
    
    
    @PostMapping("/jobs/{jobId}/apply")
    public ResponseEntity<?> applyForJob(
            Authentication authentication,
            @PathVariable Long jobId,
            @RequestBody ApplicationRequest request
    ) {
        return ResponseEntity.ok(
                candidateService.applyForJob(authentication.getName(), jobId, request)
        );
    }

    @GetMapping("/applications")
    public ResponseEntity<?> getMyApplications(Authentication authentication) {
        User candidate = userRepository.findByEmail(authentication.getName())
                .orElseThrow();

        return ResponseEntity.ok(
        applicationRepository.findByCandidate(candidate)
                .stream()
                .map(ApplicationResponse::new)
                .toList()
);
    }
    
    @PostMapping("/resume")
    public ResponseEntity<?> uploadResume(
            Authentication authentication,
            @RequestParam("file") MultipartFile file
    ) throws Exception {
        User candidate = userRepository.findByEmail(authentication.getName())
                .orElseThrow();

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("File is empty");
        }

        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
            return ResponseEntity.badRequest().body("Only PDF files are allowed");
        }

        Path uploadPath = Paths.get(resumeDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String filename = UUID.randomUUID() + "_" + originalFilename;
        Path filePath = uploadPath.resolve(filename);

        Files.copy(file.getInputStream(), filePath);

        CandidateProfile profile = candidateProfileRepository.findByUser(candidate)
                .orElse(new CandidateProfile());

        profile.setUser(candidate);
        profile.setResumeUrl(filePath.toString().replace("\\", "/"));

        CandidateProfile savedProfile = candidateProfileRepository.save(profile);

        return ResponseEntity.ok(savedProfile);
    }
    
    @GetMapping("/resume")
    public ResponseEntity<?> getMyResume(Authentication authentication) throws Exception {
        User candidate = userRepository.findByEmail(authentication.getName())
                .orElseThrow();

        CandidateProfile profile = candidateProfileRepository.findByUser(candidate)
                .orElse(null);

        if (profile == null || profile.getResumeUrl() == null) {
            return ResponseEntity.notFound().build();
        }

        Path filePath = Paths.get(profile.getResumeUrl());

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