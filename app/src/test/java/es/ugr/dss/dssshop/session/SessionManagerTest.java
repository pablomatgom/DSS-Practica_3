package es.ugr.dss.dssshop.session;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

/** Sesión y permisos por rol: ADMIN gestiona y borra, MANAGER solo gestiona, USER nada. */
public class SessionManagerTest {

    private SessionManager session;

    @Before
    public void setUp() {
        session = SessionManager.getInstance();
        session.logout();
    }

    @After
    public void tearDown() {
        session.logout(); // es un singleton: no dejamos sesión para otros tests
    }

    @Test
    public void startsLoggedOut() {
        assertFalse(session.isLoggedIn());
        assertNull(session.getUsername());
        assertNull(session.getAuthorizationHeader());
        assertFalse(session.canManage());
        assertFalse(session.canDelete());
    }

    @Test
    public void credentialsLogInButGrantNoRolesYet() {
        session.setCredentials("admin", "admin");

        assertTrue(session.isLoggedIn());
        assertEquals("admin", session.getUsername());
        // Los roles solo valen cuando el servidor acepta las credenciales (setRoles)
        assertFalse(session.canManage());
    }

    @Test
    public void adminCanManageAndDelete() {
        session.setCredentials("admin", "admin");
        session.setRoles(Collections.singletonList("ADMIN"));

        assertTrue(session.canManage());
        assertTrue(session.canDelete());
    }

    @Test
    public void managerCanManageButNotDelete() {
        session.setCredentials("manager", "manager");
        session.setRoles(Collections.singletonList("MANAGER"));

        assertTrue(session.canManage());
        assertFalse(session.canDelete());
    }

    @Test
    public void plainUserCanDoNeither() {
        session.setCredentials("user", "user");
        session.setRoles(Collections.singletonList("USER"));

        assertFalse(session.canManage());
        assertFalse(session.canDelete());
    }

    @Test
    public void nullRolesAreTreatedAsNoRoles() {
        session.setCredentials("user", "user");
        session.setRoles(null);

        assertTrue(session.getRoles().isEmpty());
        assertFalse(session.canManage());
    }

    @Test
    public void authorizationHeaderIsHttpBasic() {
        session.setCredentials("admin", "admin");

        // base64("admin:admin")
        assertEquals("Basic YWRtaW46YWRtaW4=", session.getAuthorizationHeader());
    }

    @Test
    public void logoutClearsEverything() {
        session.setCredentials("admin", "admin");
        session.setRoles(Arrays.asList("ADMIN", "MANAGER"));

        session.logout();

        assertFalse(session.isLoggedIn());
        assertTrue(session.getRoles().isEmpty());
        assertNull(session.getAuthorizationHeader());
        assertFalse(session.canManage());
    }

    @Test
    public void newCredentialsDropPreviousRoles() {
        session.setCredentials("admin", "admin");
        session.setRoles(Collections.singletonList("ADMIN"));

        session.setCredentials("user", "user");

        assertFalse(session.canDelete());
        assertTrue(session.getRoles().isEmpty());
    }

    @Test
    public void rolesListCannotBeModifiedFromOutside() {
        session.setCredentials("admin", "admin");
        session.setRoles(Collections.singletonList("ADMIN"));

        assertThrows(UnsupportedOperationException.class, () -> session.getRoles().add("HACKER"));
        assertFalse(session.getRoles().contains("HACKER"));
    }
}
