package com.authnz.controller;

import com.authnz.dto.LoginRequest;
import com.authnz.dto.TokenResponse;
import com.authnz.service.AuthService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;
	private final List<String> enabledOAuthProviders;

	public AuthController(AuthService authService, List<String> enabledOAuthProviders) {
		this.authService = authService;
		this.enabledOAuthProviders = enabledOAuthProviders;
	}

	@GetMapping("/oauth-providers")
	public List<String> oauthProviders() {
		return enabledOAuthProviders;
	}

	@PostMapping("/login")
	public TokenResponse login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request.username(), request.password());
	}
}
