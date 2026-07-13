package com.authnz.service;

import com.authnz.domain.AuthProvider;
import com.authnz.domain.Role;
import com.authnz.domain.User;
import com.authnz.dto.TokenResponse;
import com.authnz.repository.UserRepository;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final TokenService tokenService;

	public AuthService(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			TokenService tokenService
	) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.tokenService = tokenService;
	}

	public TokenResponse login(String username, String password) {
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> unauthorized("Invalid username or password"));

		if (user.getProvider() != AuthProvider.LOCAL) {
			throw new ResponseStatusException(
					HttpStatus.UNAUTHORIZED,
					"This account must sign in with Google or Facebook"
			);
		}

		if (!user.isLocalAdminUser()) {
			throw new ResponseStatusException(
					HttpStatus.UNAUTHORIZED,
					"This account must sign in with Google or Facebook"
			);
		}

		if (user.getPasswordHash() == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
			throw unauthorized("Invalid username or password");
		}

		return tokenService.generateTokens(user);
	}

	public User provisionOAuthMember(AuthProvider provider, String subjectId, String email, String displayName) {
		return userRepository.findByProviderAndProviderSubjectId(provider, subjectId)
				.map(existing -> validateOAuthUser(existing, provider))
				.orElseGet(() -> createOAuthMember(provider, subjectId, email, displayName));
	}

	private User validateOAuthUser(User user, AuthProvider provider) {
		if (user.getProvider() != provider) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account uses a different sign-in method");
		}
		if (!user.hasRole(Role.MEMBER)) {
			throw new ResponseStatusException(
					HttpStatus.UNAUTHORIZED,
					"This account must sign in with username and password"
			);
		}
		return user;
	}

	private User createOAuthMember(AuthProvider provider, String subjectId, String email, String displayName) {
		User user = new User();
		user.setProvider(provider);
		user.setProviderSubjectId(subjectId);
		user.setEmail(email != null ? email : displayName + "@oauth.local");
		user.setRoles(Set.of(Role.MEMBER));
		return userRepository.save(user);
	}

	private ResponseStatusException unauthorized(String message) {
		return new ResponseStatusException(HttpStatus.UNAUTHORIZED, message);
	}
}
