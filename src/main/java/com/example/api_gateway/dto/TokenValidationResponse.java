package com.example.api_gateway.dto;

import java.util.List;

public class TokenValidationResponse {
    private String username;
    private List<String> roles;
    private boolean valid;

    public TokenValidationResponse() {}

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }
}
