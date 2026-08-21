package com.portal.repository;

import com.portal.entity.Company;
import com.portal.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByCreatedBy(User user);
}