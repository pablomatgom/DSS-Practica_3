package es.ugr.dss.dssshop.fragment;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.session.SessionManager;

/**
 * Pestaña Gestión. Solo decide qué pantalla mostrar dentro de ella, que es
 * LoginFragment si no hay sesión y ManageFragment si la hay.
 *
 * Las pantallas hijas llaman a showCorrectScreen() cuando la sesión cambia
 * (login, logout o sesión caducada).
 */
public class AdminFragment extends Fragment {

    private final SessionManager session = SessionManager.getInstance();

    public AdminFragment() {
        super(R.layout.fragment_admin);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        showCorrectScreen();
    }

    /**
     * Se ejecuta al entrar y al salir de la pestaña. Al entrar, recarga la lista de productos
     * si hay sesión, porque el catálogo pudo cambiar, y si no comprueba la pantalla que toca.
     */
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);

        if (hidden) {
            return;
        }

        Fragment current = getChildFragmentManager().findFragmentById(R.id.adminContainer);

        if (current instanceof ManageFragment && session.isLoggedIn()) {
            ((ManageFragment) current).refresh();
        } else {
            showCorrectScreen();
        }
    }

    /**
     * Muestra LoginFragment o ManageFragment según la sesión y no hace nada si ya es el correcto.
     * Lo llaman también LoginFragment y ManageFragment cuando el usuario entra o sale.
     */
    public void showCorrectScreen() {
        boolean logged = session.isLoggedIn();
        Fragment current = getChildFragmentManager().findFragmentById(R.id.adminContainer);
        if (current != null && (current instanceof ManageFragment) == logged) {
            return;
        }

        getChildFragmentManager().beginTransaction()
                .replace(R.id.adminContainer, logged ? new ManageFragment() : new LoginFragment())
                .commit();
    }
}
