package com.authnz.dto;

import java.util.Set;

public record TokenResponse(
		String accessToken,
		String refreshToken,
		String tokenType,
		long expiresIn,
		String username,
		String email,
		Set<String> roles
) {
}
