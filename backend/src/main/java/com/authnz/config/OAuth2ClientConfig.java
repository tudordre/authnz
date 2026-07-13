package com.authnz.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.IdTokenClaimNames;
import org.springframework.util.StringUtils;

@Configuration
public class OAuth2ClientConfig {

	@Bean
	public List<String> enabledOAuthProviders(
			@Value("${GOOGLE_CLIENT_ID:}") String googleClientId,
			@Value("${FACEBOOK_CLIENT_ID:}") String facebookClientId
	) {
		List<String> providers = new ArrayList<>();
		if (StringUtils.hasText(googleClientId)) {
			providers.add("google");
		}
		if (StringUtils.hasText(facebookClientId)) {
			providers.add("facebook");
		}
		return providers;
	}

	@Bean
	public ClientRegistrationRepository clientRegistrationRepository(
			@Value("${GOOGLE_CLIENT_ID:}") String googleClientId,
			@Value("${GOOGLE_CLIENT_SECRET:}") String googleClientSecret,
			@Value("${FACEBOOK_CLIENT_ID:}") String facebookClientId,
			@Value("${FACEBOOK_CLIENT_SECRET:}") String facebookClientSecret,
			AuthnzProperties properties
	) {
		List<ClientRegistration> registrations = new ArrayList<>();
		String redirectBase = properties.getIssuerUri() + "/login/oauth2/code/";

		if (StringUtils.hasText(googleClientId)) {
			registrations.add(ClientRegistration.withRegistrationId("google")
					.clientId(googleClientId)
					.clientSecret(googleClientSecret)
					.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
					.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
					.redirectUri(redirectBase + "{registrationId}")
					.scope("openid", "profile", "email")
					.authorizationUri("https://accounts.google.com/o/oauth2/v2/auth")
					.tokenUri("https://oauth2.googleapis.com/token")
					.userInfoUri("https://openidconnect.googleapis.com/v1/userinfo")
					.jwkSetUri("https://www.googleapis.com/oauth2/v3/certs")
					.userNameAttributeName(IdTokenClaimNames.SUB)
					.clientName("Google")
					.build());
		}

		if (StringUtils.hasText(facebookClientId)) {
			registrations.add(ClientRegistration.withRegistrationId("facebook")
					.clientId(facebookClientId)
					.clientSecret(facebookClientSecret)
					.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
					.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
					.redirectUri(redirectBase + "{registrationId}")
					.scope("public_profile")
					.authorizationUri("https://www.facebook.com/v20.0/dialog/oauth")
					.tokenUri("https://graph.facebook.com/v20.0/oauth/access_token")
					.userInfoUri("https://graph.facebook.com/v20.0/me?fields=id,name")
					.userNameAttributeName("id")
					.clientName("Facebook")
					.build());
		}

		if (registrations.isEmpty()) {
			return registrationId -> null;
		}

		return new InMemoryClientRegistrationRepository(registrations.toArray(ClientRegistration[]::new));
	}
}
