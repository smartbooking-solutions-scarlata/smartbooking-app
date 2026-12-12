package com.smartbooking.app;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.smartbooking.app.utils.SesionHelper;
import com.smartbooking.app.utils.TokenManager;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tokenManager = new TokenManager(this);

        TextView tvBienvenida = findViewById(R.id.tvBienvenida);
        Button btnLogout = findViewById(R.id.btnLogout);

        String nombre = tokenManager.getNombre();
        if (nombre != null && !nombre.isEmpty()) {
            tvBienvenida.setText(getString(R.string.bienvenida, nombre));
        }

        btnLogout.setOnClickListener(v -> SesionHelper.cerrarSesion(this));
        Button btnPerfil = findViewById(R.id.btnPerfil);
        btnPerfil.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PerfilActivity.class)));

        Button btnReservas = findViewById(R.id.btnReservas);
        btnReservas.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ReservasActivity.class)));

        Button btnUsuarios = findViewById(R.id.btnUsuarios);
        if ("administrador".equals(tokenManager.getRol())) {
            btnUsuarios.setVisibility(View.VISIBLE);
            btnUsuarios.setOnClickListener(v ->
                    startActivity(new Intent(MainActivity.this, UsuariosActivity.class)));
        }

        Button btnContacto = findViewById(R.id.btnContacto);
        btnContacto.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ContactoActivity.class)));

        Button btnSala = findViewById(R.id.btnSala);
        btnSala.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SalaActivity.class)));
    }
}




