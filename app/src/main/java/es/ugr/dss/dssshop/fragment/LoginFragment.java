package es.ugr.dss.dssshop.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.session.LoginHelper;
import es.ugr.dss.dssshop.util.Notifier;

/**
 * Pantalla de inicio de sesión de la pestaña Gestión.
 * */
public class LoginFragment extends Fragment {

    private EditText editUser;
    private EditText editPassword;
    private Button btnLogin;

    public LoginFragment() {
        super(R.layout.fragment_login);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        editUser = view.findViewById(R.id.editUser);
        editPassword = view.findViewById(R.id.editPassword);
        btnLogin = view.findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> login());
    }

    /**
     * Intenta iniciar sesión con los datos escritos. Si es correcto, AdminFragment cambia
     * a la pantalla de gestión y si falla, se muestra el error y se reactiva el botón.
     */
    private void login() {
        btnLogin.setEnabled(false);

        LoginHelper.login(
                editUser.getText().toString().trim(),
                editPassword.getText().toString(),

                new LoginHelper.Listener() {
                    @Override
                    public void onLoggedIn() {
                        Fragment parent = getParentFragment();

                        if (parent instanceof AdminFragment) {
                            ((AdminFragment) parent).showCorrectScreen();
                        }
                    }

                    @Override
                    public void onFailed(@NonNull String message) {
                        btnLogin.setEnabled(true);
                        Notifier.error(getView(), message);
                    }
                });
    }
}
