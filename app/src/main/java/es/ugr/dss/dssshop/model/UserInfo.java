package es.ugr.dss.dssshop.model;

import java.util.List;

/**
 * Respuesta de GET /api/me, con el nombre del usuario y sus roles.
 * */
public class UserInfo {
    private String username;
    private List<String> roles;

    public String getUsername() {
        return username;
    }

    public List<String> getRoles() {
        return roles;
    }
}
