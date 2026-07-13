package com.authnz.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class OAuth2LoginFailureHandler extends SimpleUrlAuthenticationFailureHandler {

	private static final Logger log = LoggerFactory.getLogger(OAuth2LoginFailureHandler.class);

	private final AuthnzProperties properties;

	public OAuth2LoginFailureHandler(AuthnzProperties properties) {
		this.properties = properties;
	}

	@Override
	public void onAuthenticationFailure(
			HttpServletRequest request,
			HttpServletResponse response,
			AuthenticationException exception
	) throws IOException {
		log.warn("OAuth login failed: {}", exception.getMessage(), exception);

		String redirectUrl = UriComponentsBuilder
				.fromUriString(properties.getFrontendUrl() + "/login")
				.queryParam("oauth_error", encode(resolveMessage(exception)))
				.build(true)
				.toUriString();

		getRedirectStrategy().sendRedirect(request, response, redirectUrl);
	}

	private String resolveMessage(AuthenticationException exception) {
		String message = exception.getMessage();
		if (message == null || message.isBlank()) {
			return "OAuth sign-in failed. Check provider credentials and redirect URI.";
		}
		if ("Invalid credentials".equalsIgnoreCase(message) || message.toLowerCase().contains("invalid_client")) {
			return "Google OAuth rejected the client credentials. Verify GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET, and add redirect URI http://localhost:8080/login/oauth2/code/google in Google Cloud Console.";
		}
		return message;
	}

	private String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}
}
