package com.authnz.repository;

import com.authnz.domain.AuthProvider;
import com.authnz.domain.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByUsername(String username);

	Optional<User> findByProviderAndProviderSubjectId(AuthProvider provider, String providerSubjectId);
}
