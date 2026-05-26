package net.etfbl.Project.dto;

import net.etfbl.Project.model.Role;

public class AuthResponse {

    private String token;
    private Long userId;
    private Role role;
    private Long entityId;

    public AuthResponse(String token, Long userId, Role role, Long entityId) {
        this.token = token;
        this.userId = userId;
        this.role = role;
        this.entityId = entityId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

}
