package ru.diasoft.library.dto.response;

import java.util.ArrayList;
import java.util.List;

public class AuthenticationResponse {

    private String token;
    private String type = "Bearer";
    private String username;
    private String role;
    private List<String> permissions;

    public AuthenticationResponse() {}

    public AuthenticationResponse(String token, String username, String role, List<String> permissions) {
        this.token = token;
        this.username = username;
        this.role = role;
        this.permissions = permissions != null ? new ArrayList<>(permissions) : new ArrayList<>();
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public List<String> getPermissions() {
        return new ArrayList<>(permissions);
    }

    public void setPermissions(List<String> permissions) {
        this.permissions = permissions != null ? new ArrayList<>(permissions) : new ArrayList<>();
    }
}