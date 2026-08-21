package com.portal.repository;

import com.portal.entity.Application;
import com.portal.entity.Job;
import com.portal.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByCandidateAndJob(User candidate, Job job);
    List<Application> findByCandidate(User candidate);
    List<Application> findByJob(Job job);
}