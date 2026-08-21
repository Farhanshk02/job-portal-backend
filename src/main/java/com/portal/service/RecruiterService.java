package com.portal.service;

import com.portal.dto.ApplicationResponse;
import com.portal.dto.ApplicationStatusUpdateRequest;
import com.portal.dto.JobRequest;
import com.portal.dto.JobResponse;
import com.portal.entity.Application;
import com.portal.entity.Company;
import com.portal.entity.Job;
import com.portal.entity.User;
import com.portal.enums.JobStatus;
import com.portal.exception.BadRequestException;
import com.portal.exception.ResourceNotFoundException;
import com.portal.repository.ApplicationRepository;
import com.portal.repository.CompanyRepository;
import com.portal.repository.JobRepository;
import com.portal.repository.UserRepository;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class RecruiterService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    public RecruiterService(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            JobRepository jobRepository,
            ApplicationRepository applicationRepository
    ) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    public JobResponse createJob(String email, JobRequest request) {
        User recruiter = userRepository.findByEmail(email).orElseThrow();

        Company company = companyRepository.findByCreatedBy(recruiter)
                .orElseThrow(() -> new BadRequestException("Create company profile first"));

        Job job = new Job();
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setEmploymentType(request.getEmploymentType());
        job.setExperienceMin(request.getExperienceMin());
        job.setExperienceMax(request.getExperienceMax());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setSkills(request.getSkills());
        job.setStatus(request.getStatus() == null ? JobStatus.OPEN : request.getStatus());
        job.setCompany(company);
        job.setPostedBy(recruiter);

        return new JobResponse(jobRepository.save(job));
    }
    
    public JobResponse updateJob(String email, Long jobId, JobRequest request) {
        User recruiter = userRepository.findByEmail(email).orElseThrow();

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (!job.getPostedBy().getId().equals(recruiter.getId())) {
            throw new BadRequestException("You can update only your own jobs");
        }

        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setEmploymentType(request.getEmploymentType());
        job.setExperienceMin(request.getExperienceMin());
        job.setExperienceMax(request.getExperienceMax());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setSkills(request.getSkills());

        if (request.getStatus() != null) {
            job.setStatus(request.getStatus());
        }

        return new JobResponse(jobRepository.save(job));
    }

    public String closeJob(String email, Long jobId) {
        User recruiter = userRepository.findByEmail(email).orElseThrow();

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (!job.getPostedBy().getId().equals(recruiter.getId())) {
            throw new BadRequestException("You can delete only your own jobs");
        }

        job.setStatus(JobStatus.CLOSED);
        jobRepository.save(job);

        return "Job closed successfully";
    }
    
    public List<ApplicationResponse> getApplicants(String email, Long jobId) {
        User recruiter = userRepository.findByEmail(email).orElseThrow();

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (!job.getPostedBy().getId().equals(recruiter.getId())) {
            throw new BadRequestException("You can view applicants only for your own jobs");
        }

        return applicationRepository.findByJob(job)
                .stream()
                .map(ApplicationResponse::new)
                .toList();
    }

    public ApplicationResponse updateApplicationStatus(
            String email,
            Long applicationId,
            ApplicationStatusUpdateRequest request
    ) {
        User recruiter = userRepository.findByEmail(email).orElseThrow();

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        Job job = application.getJob();

        if (!job.getPostedBy().getId().equals(recruiter.getId())) {
            throw new BadRequestException("You can update only your own job applications");
        }

        application.setStatus(request.getStatus());

        return new ApplicationResponse(applicationRepository.save(application));
    }
}