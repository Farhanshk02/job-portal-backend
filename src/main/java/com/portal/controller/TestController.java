package com.portal.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/secure-test")
    public String secureTest() {
        return "You are authenticated";
    }
    
    @GetMapping("/api/candidate/test")
    public String candidateTest() {
        return "Candidate access";
    }

    @GetMapping("/api/recruiter/test")
    public String recruiterTest() {
        return "Recruiter access";
    }

    @GetMapping("/api/admin/test")
    public String adminTest() {
        return "Admin access";
    }
}