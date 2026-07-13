package com.authnz.domain;

import java.util.EnumSet;
import java.util.Set;

public enum Role {
	MEMBER,
	ADMIN,
	SUPER_ADMIN;

	public Set<Role> impliedRoles() {
		return switch (this) {
			case MEMBER -> EnumSet.of(MEMBER);
			case ADMIN -> EnumSet.of(MEMBER, ADMIN);
			case SUPER_ADMIN -> EnumSet.of(MEMBER, ADMIN, SUPER_ADMIN);
		};
	}

	public static Set<Role> expand(Set<Role> assignedRoles) {
		Set<Role> effectiveRoles = EnumSet.noneOf(Role.class);
		for (Role role : assignedRoles) {
			effectiveRoles.addAll(role.impliedRoles());
		}
		return effectiveRoles;
	}
}
