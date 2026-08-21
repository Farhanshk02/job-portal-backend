package com.portal.service;

import com.portal.dto.ApplicationRequest;
import com.portal.dto.ApplicationResponse;
import com.portal.entity.Application;
import com.portal.entity.CandidateProfile;
import com.portal.entity.Job;
import com.portal.entity.User;
import com.portal.enums.ApplicationStatus;
import com.portal.enums.JobStatus;
import com.portal.exception.BadRequestException;
import com.portal.exception.ResourceNotFoundException;
import com.portal.repository.ApplicationRepository;
import com.portal.repository.CandidateProfileRepository;
import com.portal.repository.JobRepository;
import com.portal.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class CandidateService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final CandidateProfileRepository candidateProfileRepository;

    public CandidateService(
            UserRepository userRepository,
            JobRepository jobRepository,
            ApplicationRepository applicationRepository,
            CandidateProfileRepository candidateProfileRepository
    ) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.candidateProfileRepository = candidateProfileRepository;
    }

    public ApplicationResponse applyForJob(String email, Long jobId, ApplicationRequest request) {
        User candidate = userRepository.findByEmail(email).orElseThrow();

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (job.getStatus() != JobStatus.OPEN) {
        	throw new BadRequestException("Job not available");
        }

        if (applicationRepository.existsByCandidateAndJob(candidate, job)) {
        	throw new BadRequestException("You already applied for this job");
        }

        String resumeUrl = request.getResumeUrl();

        if (resumeUrl == null || resumeUrl.isBlank() || resumeUrl.equals("resume.pdf")) {
            CandidateProfile profile = candidateProfileRepository.findByUser(candidate)
                    .orElse(null);

            if (profile != null) {
                resumeUrl = profile.getResumeUrl();
            }
        }

        Application application = new Application();
        application.setCandidate(candidate);
        application.setJob(job);
        application.setResumeUrl(resumeUrl);
        application.setCoverLetter(request.getCoverLetter());
        application.setStatus(ApplicationStatus.APPLIED);

        return new ApplicationResponse(applicationRepository.save(application));
    }
}