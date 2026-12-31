package com.nielsen.login_auth_api.model.enums;

public enum UsuarioRoles {

    ADMIN("admin"),
    USER("user");

    private final String role;

    UsuarioRoles(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }
}
