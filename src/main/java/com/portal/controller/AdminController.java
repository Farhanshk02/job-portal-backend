package com.portal.controller;

import com.portal.dto.UserResponse;
import com.portal.repository.CompanyRepository;
import com.portal.repository.JobRepository;
import com.portal.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;

    public AdminController(
            UserRepository userRepository,
            JobRepository jobRepository,
            CompanyRepository companyRepository
    ) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.companyRepository = companyRepository;
    }

    @GetMapping("/users")
    public ResponseEntity<?> getUsers() {
        return ResponseEntity.ok(
                userRepository.findAll()
                        .stream()
                        .map(UserResponse::new)
                        .toList()
        );
    }
    @PatchMapping("/users/{userId}/enabled")
    public ResponseEntity<?> updateUserEnabled(
            @PathVariable Long userId,
            @RequestParam boolean enabled
    ) {
        return userRepository.findById(userId)
                .map(user -> {
                    user.setEnabled(enabled);
                    return ResponseEntity.ok(userRepository.save(user));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/jobs")
    public ResponseEntity<?> getJobs() {
        return ResponseEntity.ok(jobRepository.findAll());
    }

    @DeleteMapping("/jobs/{jobId}")
    public ResponseEntity<?> deleteJob(@PathVariable Long jobId) {
        if (!jobRepository.existsById(jobId)) {
            return ResponseEntity.notFound().build();
        }

        jobRepository.deleteById(jobId);
        return ResponseEntity.ok("Job deleted successfully");
    }

    @GetMapping("/companies")
    public ResponseEntity<?> getCompanies() {
        return ResponseEntity.ok(companyRepository.findAll());
    }

    @DeleteMapping("/companies/{companyId}")
    public ResponseEntity<?> deleteCompany(@PathVariable Long companyId) {
        if (!companyRepository.existsById(companyId)) {
            return ResponseEntity.notFound().build();
        }

        companyRepository.deleteById(companyId);
        return ResponseEntity.ok("Company deleted successfully");
    }
}