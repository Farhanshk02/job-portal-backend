package com.portal.controller;

import com.portal.dto.LoginRequest;
import com.portal.dto.RegisterRequest;
import com.portal.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
//@AllArgsConstructor
public class AuthController {
	private final AuthService authService;

	public AuthController(AuthService authService) {
	    this.authService = authService;
	}

	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
	    return ResponseEntity.ok(authService.register(request));
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
	    return ResponseEntity.ok(authService.login(request));
	}
	
	@GetMapping("/me")
	public ResponseEntity<?> me(Authentication authentication) {
	    return ResponseEntity.ok(authService.me(authentication.getName()));
	}
    
    @GetMapping("/api/secure-test")
    public String secureTest() {
        return "You are authenticated";
    }
    
    
}