package com.portal.repository;

import com.portal.entity.Job;
import com.portal.entity.User;
import com.portal.enums.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JobRepository extends JpaRepository<Job, Long> {

    java.util.List<Job> findByPostedBy(User user);

    java.util.List<Job> findByStatus(JobStatus status);

    @Query("""
            SELECT j FROM Job j
            WHERE j.status = 'OPEN'
            AND (:keyword IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(j.skills) LIKE LOWER(CONCAT('%', :keyword, '%')))
            AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
            """)
    Page<Job> searchOpenJobs(String keyword, String location, Pageable pageable);
}