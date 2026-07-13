package com.authnz.config;

import com.authnz.domain.AuthProvider;
import com.authnz.domain.User;
import com.authnz.dto.TokenResponse;
import com.authnz.service.AuthService;
import com.authnz.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

	private final AuthService authService;
	private final TokenService tokenService;
	private final AuthnzProperties properties;

	public OAuth2LoginSuccessHandler(
			AuthService authService,
			TokenService tokenService,
			AuthnzProperties properties
	) {
		this.authService = authService;
		this.tokenService = tokenService;
		this.properties = properties;
	}

	@Override
	public void onAuthenticationSuccess(
			HttpServletRequest request,
			HttpServletResponse response,
			Authentication authentication
	) throws IOException {
		OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
		AuthProvider provider = mapProvider(oauthToken.getAuthorizedClientRegistrationId());
		OAuth2User oauth2User = oauthToken.getPrincipal();
		String subjectId = oauth2User.getName();
		String email = oauth2User.getAttribute("email");
		String name = oauth2User.getAttribute("name");

		User user = authService.provisionOAuthMember(provider, subjectId, email, name);
		TokenResponse tokens = tokenService.generateTokens(user);

		String redirectUrl = UriComponentsBuilder
				.fromUriString(properties.getFrontendUrl() + "/auth/callback")
				.queryParam("access_token", encode(tokens.accessToken()))
				.queryParam("refresh_token", encode(tokens.refreshToken()))
				.queryParam("token_type", tokens.tokenType())
				.queryParam("expires_in", tokens.expiresIn())
				.queryParam("username", encode(user.getUsername()))
				.queryParam("email", encode(user.getEmail()))
				.queryParam("roles", encode(String.join(",", tokens.roles())))
				.build(true)
				.toUriString();

		getRedirectStrategy().sendRedirect(request, response, redirectUrl);
	}

	private AuthProvider mapProvider(String registrationId) {
		return switch (registrationId) {
			case "google" -> AuthProvider.GOOGLE;
			case "facebook" -> AuthProvider.FACEBOOK;
			default -> throw new IllegalStateException("Unsupported OAuth provider: " + registrationId);
		};
	}

	private String encode(String value) {
		if (value == null) {
			return "";
		}
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}
}
