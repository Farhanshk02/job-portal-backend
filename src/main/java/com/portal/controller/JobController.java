package com.portal.controller;

import com.portal.dto.JobResponse;
import com.portal.entity.Job;
import com.portal.enums.JobStatus;
import com.portal.exception.ResourceNotFoundException;
import com.portal.repository.JobRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobRepository jobRepository;

    public JobController(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }
    
    @GetMapping
    public ResponseEntity<?> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            Pageable pageable
    ) {
        Page<Job> jobs = jobRepository.searchOpenJobs(keyword, location, pageable);
        return ResponseEntity.ok(jobs.map(JobResponse::new));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getJobById(@PathVariable Long id) {
        Job job = jobRepository.findById(id)
                .orElse(null);

        if (job == null || job.getStatus() != JobStatus.OPEN) {
        	throw new ResourceNotFoundException("Job not found");
        }
        return ResponseEntity.ok(new JobResponse(job));
    }
}