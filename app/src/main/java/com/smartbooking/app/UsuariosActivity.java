package com.smartbooking.app;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.smartbooking.app.data.api.ApiClient;
import com.smartbooking.app.data.model.Usuario;
import com.smartbooking.app.ui.UsuariosAdapter;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.smartbooking.app.data.model.UsuarioActivoRequest;
import com.smartbooking.app.utils.TokenManager;


public class UsuariosActivity extends AppCompatActivity {

    private RecyclerView rvUsuarios;
    private ProgressBar pbUsuarios;
    private TextView tvVacio;
    private LinearLayout llError;
    private TextView tvError;
    private Button btnReintentar;
    private UsuariosAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usuarios);

        MaterialToolbar toolbar = findViewById(R.id.toolbarUsuarios);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvUsuarios = findViewById(R.id.rvUsuarios);
        pbUsuarios = findViewById(R.id.pbUsuarios);
        tvVacio = findViewById(R.id.tvUsuariosVacio);
        llError = findViewById(R.id.llUsuariosError);
        tvError = findViewById(R.id.tvUsuariosError);
        btnReintentar = findViewById(R.id.btnUsuariosReintentar);

        int idPropio = new TokenManager(this).getIdUsuario();
        adapter = new UsuariosAdapter(idPropio, this::confirmarCambioEstado);
        rvUsuarios.setLayoutManager(new LinearLayoutManager(this));
        rvUsuarios.setAdapter(adapter);

        btnReintentar.setOnClickListener(v -> cargarUsuarios());

        cargarUsuarios();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void cargarUsuarios() {
        mostrarSolo(pbUsuarios);

        ApiClient.getService(this).listarUsuarios()
                .enqueue(new Callback<List<Usuario>>() {
                    @Override
                    public void onResponse(Call<List<Usuario>> call, Response<List<Usuario>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Usuario> lista = response.body();
                            if (lista.isEmpty()) {
                                mostrarSolo(tvVacio);
                            } else {
                                adapter.setUsuarios(lista);
                                mostrarSolo(rvUsuarios);
                            }
                        } else if (response.code() == 403) {
                            mostrarError(R.string.usuarios_error_permiso, false);
                        } else {
                            mostrarError(R.string.usuarios_error_servidor, true);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Usuario>> call, Throwable t) {
                        mostrarError(R.string.usuarios_error_red, true);
                    }
                });
    }

    private void confirmarCambioEstado(Usuario usuario) {
        int idMensaje = usuario.isActivo()
                ? R.string.usuarios_confirmar_desactivar
                : R.string.usuarios_confirmar_activar;
        String nombre = usuario.getNombre() + " " + usuario.getApellido();

        new AlertDialog.Builder(this)
                .setTitle(R.string.usuarios_confirmar_titulo)
                .setMessage(getString(idMensaje, nombre))
                .setPositiveButton(R.string.usuarios_confirmar_si,
                        (d, which) -> cambiarEstado(usuario))
                .setNegativeButton(R.string.usuarios_confirmar_no, null)
                .show();
    }

    private void cambiarEstado(Usuario usuario) {
        boolean nuevoEstado = !usuario.isActivo();

        ApiClient.getService(this)
                .actualizarUsuario(usuario.getIdUsuario(), new UsuarioActivoRequest(nuevoEstado))
                .enqueue(new Callback<Usuario>() {
                    @Override
                    public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            adapter.reemplazarUsuario(response.body());
                        } else {
                            Toast.makeText(UsuariosActivity.this,
                                    R.string.usuarios_cambio_error, Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Usuario> call, Throwable t) {
                        Toast.makeText(UsuariosActivity.this,
                                R.string.usuarios_cambio_error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void mostrarError(int idTexto, boolean permitirReintentar) {
        tvError.setText(idTexto);
        btnReintentar.setVisibility(permitirReintentar ? View.VISIBLE : View.GONE);
        mostrarSolo(llError);
    }

    private void mostrarSolo(View visible) {
        rvUsuarios.setVisibility(View.GONE);
        pbUsuarios.setVisibility(View.GONE);
        tvVacio.setVisibility(View.GONE);
        llError.setVisibility(View.GONE);
        visible.setVisibility(View.VISIBLE);
    }
}