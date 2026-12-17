package net.etfbl.Project.security;

import net.etfbl.Project.model.Role;

/**
 * The authenticated caller, built from the JWT by {@link JwtAuthenticatorFilter}.
 * entityId is the id of the caller's Student, Company or Faculty row, depending on role.
 */
public record AuthUser(String email, Role role, Long entityId) {

    public boolean is(Role r) {
        return role == r;
    }
}
