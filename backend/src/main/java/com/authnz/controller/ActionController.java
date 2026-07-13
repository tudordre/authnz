package com.authnz.controller;

import com.authnz.dto.ActionResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/actions")
public class ActionController {

	@PostMapping("/admin")
	@PreAuthorize("hasRole('ADMIN')")
	public ActionResponse runAsAdmin() {
		return new ActionResponse("Admin action executed");
	}

	@PostMapping("/member")
	@PreAuthorize("hasRole('MEMBER')")
	public ActionResponse runAsMember() {
		return new ActionResponse("Member action executed");
	}

	@PostMapping("/super-admin")
	@PreAuthorize("hasRole('SUPER_ADMIN')")
	public ActionResponse runAsSuperAdmin() {
		return new ActionResponse("Super admin action executed");
	}
}
