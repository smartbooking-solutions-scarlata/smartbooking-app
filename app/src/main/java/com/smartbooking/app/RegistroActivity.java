package com.smartbooking.app;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.smartbooking.app.data.api.ApiClient;
import com.smartbooking.app.data.model.RegistroRequest;

import java.io.IOException;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.google.android.material.appbar.MaterialToolbar;

public class RegistroActivity extends AppCompatActivity {

    private TextInputLayout tilNombre, tilApellido, tilEmail, tilPassword, tilPasswordConfirm;
    private TextInputEditText etNombre, etApellido, etEmail, etPassword, etPasswordConfirm;
    private Button btnRegistro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        MaterialToolbar toolbar = findViewById(R.id.toolbarRegistro);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tilNombre = findViewById(R.id.tilNombre);
        tilApellido = findViewById(R.id.tilApellido);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilPasswordConfirm = findViewById(R.id.tilPasswordConfirm);
        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etPasswordConfirm = findViewById(R.id.etPasswordConfirm);
        btnRegistro = findViewById(R.id.btnRegistro);

        btnRegistro.setOnClickListener(v -> intentarRegistro());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private String texto(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString();
    }

    private void intentarRegistro() {
        String nombre = texto(etNombre).trim();
        String apellido = texto(etApellido).trim();
        String email = texto(etEmail).trim();
        String password = texto(etPassword);
        String confirm = texto(etPasswordConfirm);

        if (!validar(nombre, apellido, email, password, confirm)) {
            return;
        }

        btnRegistro.setEnabled(false);

        ApiClient.getService(this)
                .registro(new RegistroRequest(nombre, apellido, email, password, confirm))
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        btnRegistro.setEnabled(true);
                        if (response.isSuccessful()) {
                            Toast.makeText(RegistroActivity.this, R.string.registro_exito,
                                    Toast.LENGTH_LONG).show();
                            finish();
                        } else if (response.code() == 400) {
                            mostrarErroresDelBackend(response);
                        } else if (response.code() == 429) {
                            mostrarMensaje(R.string.registro_error_429);
                        } else {
                            mostrarMensaje(R.string.login_error_servidor);
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        btnRegistro.setEnabled(true);
                        mostrarMensaje(R.string.login_error_red);
                    }
                });
    }

    private boolean validar(String nombre, String apellido, String email,
                            String password, String confirm) {
        tilNombre.setError(null);
        tilApellido.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilPasswordConfirm.setError(null);
        boolean ok = true;

        if (nombre.isEmpty()) {
            tilNombre.setError(getString(R.string.registro_error_campo_vacio));
            ok = false;
        }
        if (apellido.isEmpty()) {
            tilApellido.setError(getString(R.string.registro_error_campo_vacio));
            ok = false;
        }
        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.login_error_email_vacio));
            ok = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.login_error_email_invalido));
            ok = false;
        }
        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.login_error_password_vacia));
            ok = false;
        } else if (password.length() < 9
                || !password.matches(".*[A-Za-z].*")
                || !password.matches(".*\\d.*")
                || !password.matches(".*[^A-Za-z0-9].*")) {
            tilPassword.setError(getString(R.string.registro_password_regla));
            ok = false;
        }
        if (confirm.isEmpty()) {
            tilPasswordConfirm.setError(getString(R.string.registro_error_campo_vacio));
            ok = false;
        } else if (!password.isEmpty() && !password.equals(confirm)) {
            tilPasswordConfirm.setError(getString(R.string.registro_error_no_coinciden));
            ok = false;
        }
        return ok;
    }

    private void mostrarErroresDelBackend(Response<Void> response) {
        try {
            if (response.errorBody() == null) {
                mostrarMensaje(R.string.login_error_servidor);
                return;
            }
            String json = response.errorBody().string();
            JsonObject obj = new Gson().fromJson(json, JsonObject.class);
            boolean mostroAlguno = false;
            for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
                TextInputLayout destino = campoPara(e.getKey());
                if (destino != null) {
                    destino.setError(textoDe(e.getValue()));
                    mostroAlguno = true;
                }
            }
            if (!mostroAlguno) {
                mostrarMensaje(R.string.login_error_400);
            }
        } catch (IOException | RuntimeException ex) {
            mostrarMensaje(R.string.login_error_servidor);
        }
    }

    private TextInputLayout campoPara(String clave) {
        switch (clave) {
            case "nombre": return tilNombre;
            case "apellido": return tilApellido;
            case "email": return tilEmail;
            case "password": return tilPassword;
            case "password_confirm": return tilPasswordConfirm;
            default: return null;
        }
    }

    private String textoDe(JsonElement valor) {
        if (valor.isJsonArray()) {
            JsonArray lista = valor.getAsJsonArray();
            StringBuilder sb = new StringBuilder();
            for (JsonElement item : lista) {
                if (sb.length() > 0) sb.append("\n");
                sb.append(item.getAsString());
            }
            return sb.toString();
        }
        return valor.getAsString();
    }

    private void mostrarMensaje(int idTexto) {
        Toast.makeText(this, idTexto, Toast.LENGTH_LONG).show();
    }
}