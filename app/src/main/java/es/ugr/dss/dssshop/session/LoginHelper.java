package es.ugr.dss.dssshop.session;

import androidx.annotation.NonNull;

import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.UserInfo;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Lógica de inicio de sesión compartida por LoginFragment y LoginDialog.
 * Fija las credenciales, las prueba contra GET /api/me y guarda los roles.
 */
public final class LoginHelper {

    private LoginHelper() { }

    /**
     * Resultado del intento. Se llama siempre desde el hilo principal.
     * */
    public interface Listener {
        void onLoggedIn();

        void onFailed(@NonNull String message);
    }

    /**
     * Intenta iniciar sesión con las credenciales dadas y avisa del resultado al listener.
     * */
    public static void login(String user, String password, @NonNull Listener listener) {
        if (user == null || user.isEmpty() || password == null || password.isEmpty()) {
            listener.onFailed("Introduce usuario y contraseña");
            return;
        }

        SessionManager session = SessionManager.getInstance();
        session.setCredentials(user, password);

        ApiClient.getProductApi().getMe().enqueue(new Callback<UserInfo>() {
            @Override
            public void onResponse(@NonNull Call<UserInfo> call, @NonNull Response<UserInfo> response) {
                if (response.isSuccessful() && response.body() != null) {
                    session.setRoles(response.body().getRoles());
                    listener.onLoggedIn();
                } else {
                    session.logout();
                    listener.onFailed(response.code() == 401
                            ? "Usuario o contraseña incorrectos"
                            : "Error del servidor: HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserInfo> call, @NonNull Throwable t) {
                session.logout();
                listener.onFailed("Error de conexión: " + t.getMessage());
            }
        });
    }
}
