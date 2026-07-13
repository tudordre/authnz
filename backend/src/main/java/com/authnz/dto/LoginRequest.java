package com.authnz.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record LoginRequest(
		@NotBlank String username,
		@NotBlank String password
) {
}
