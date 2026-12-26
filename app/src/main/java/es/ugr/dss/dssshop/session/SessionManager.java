package es.ugr.dss.dssshop.session;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import okhttp3.Credentials;

/**
 * Sesión del usuario, con las credenciales HTTP Basic y los roles que devolvió el servidor.
 *
 * Vive solo en memoria (no se guarda en SharedPreferences), así que al cerrar la app hay
 * que volver a iniciar sesión y la contraseña no queda guardada en el móvil.
 * Los métodos son synchronized porque el interceptor de red lee la sesión desde
 * el hilo de OkHttp mientras la interfaz la modifica desde el principal.
 */
public final class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();

    private String username;
    private String password;
    private List<String> roles = new ArrayList<>();

    private SessionManager() { }

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    /**
     * Fija las credenciales para poder probarlas contra el servidor (GET /api/me).
     * */
    public synchronized void setCredentials(String username, String password) {
        this.username = username;
        this.password = password;
        this.roles = new ArrayList<>();
    }

    /**
     * Se llama cuando el servidor ha aceptado las credenciales.
     * */
    public synchronized void setRoles(List<String> roles) {
        this.roles = roles != null ? new ArrayList<>(roles) : new ArrayList<>();
    }

    /**
     * Cierra la sesión y borra las credenciales y los roles.
     * */
    public synchronized void logout() {
        username = null;
        password = null;
        roles = new ArrayList<>();
    }

    /**
     * Indica si hay una sesión iniciada.
     * */
    public synchronized boolean isLoggedIn() {
        return username != null;
    }

    /**
     * Nombre del usuario con sesión, o null si no hay.
     * */
    public synchronized String getUsername() {
        return username;
    }

    /**
     * Roles del usuario, en una lista que no se puede modificar.
     * */
    public synchronized List<String> getRoles() {
        return Collections.unmodifiableList(new ArrayList<>(roles));
    }

    /**
     * ADMIN y MANAGER pueden añadir productos.
     * */
    public synchronized boolean canManage() {
        return roles.contains("ADMIN") || roles.contains("MANAGER");
    }

    /**
     * Solo ADMIN puede borrar productos.
     * */
    public synchronized boolean canDelete() {
        return roles.contains("ADMIN");
    }

    /**
     * Valor de la cabecera Authorization, o null si no hay sesión.
     * */
    public synchronized String getAuthorizationHeader() {
        return username == null ? null : Credentials.basic(username, password);
    }
}
