package es.ugr.dss.dssshop.util;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.session.LoginHelper;

/**
 * Diálogo de inicio de sesión que se puede lanzar desde cualquier pantalla
 * (por ejemplo, al pulsar Comprar sin haber iniciado sesión).
 */
public final class LoginDialog {

    private LoginDialog() { }

    /**
     * Muestra el diálogo y, si el servidor acepta las credenciales, ejecuta onSuccess.
     */
    public static void show(@NonNull Context context, @NonNull View anchor,
                            @NonNull Runnable onSuccess) {
        View content = LayoutInflater.from(context).inflate(R.layout.dialog_login, null);
        EditText editUser = content.findViewById(R.id.dialogUser);
        EditText editPassword = content.findViewById(R.id.dialogPassword);

        new MaterialAlertDialogBuilder(context)
                .setTitle("Inicia sesión para comprar")
                .setView(content)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Entrar", (dialog, which) -> LoginHelper.login(
                        editUser.getText().toString().trim(),
                        editPassword.getText().toString(),
                        new LoginHelper.Listener() {
                            @Override
                            public void onLoggedIn() {
                                onSuccess.run();
                            }

                            @Override
                            public void onFailed(@NonNull String message) {
                                Notifier.error(anchor, message);
                            }
                        }))
                .show();
    }
}
