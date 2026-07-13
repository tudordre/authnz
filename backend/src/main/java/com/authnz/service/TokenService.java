package com.authnz.service;

import com.authnz.config.AuthnzProperties;
import com.authnz.domain.Role;
import com.authnz.domain.User;
import com.authnz.dto.TokenResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

	private final JwtEncoder jwtEncoder;
	private final AuthnzProperties properties;

	public TokenService(JwtEncoder jwtEncoder, AuthnzProperties properties) {
		this.jwtEncoder = jwtEncoder;
		this.properties = properties;
	}

	public TokenResponse generateTokens(User user) {
		String subject = resolveSubject(user);
		Set<String> roles = Role.expand(user.getRoles()).stream().map(Role::name).collect(Collectors.toSet());
		Instant now = Instant.now();
		Duration accessTtl = properties.getJwt().getAccessTokenTtl();
		Duration refreshTtl = properties.getJwt().getRefreshTokenTtl();

		String accessToken = encodeToken(subject, user, roles, now, accessTtl, "access");
		String refreshToken = encodeToken(subject, user, roles, now, refreshTtl, "refresh");

		return new TokenResponse(
				accessToken,
				refreshToken,
				"Bearer",
				accessTtl.toSeconds(),
				user.getUsername(),
				user.getEmail(),
				roles
		);
	}

	private String encodeToken(
			String subject,
			User user,
			Set<String> roles,
			Instant now,
			java.time.Duration ttl,
			String tokenType
	) {
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(properties.getIssuerUri())
				.subject(subject)
				.audience(java.util.List.of("authnz-spa"))
				.issuedAt(now)
				.expiresAt(now.plus(ttl))
				.claim("roles", roles)
				.claim("email", user.getEmail())
				.claim("token_type", tokenType)
				.build();

		return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
	}

	private String resolveSubject(User user) {
		if (user.getUsername() != null && !user.getUsername().isBlank()) {
			return user.getUsername();
		}
		return user.getEmail();
	}
}
