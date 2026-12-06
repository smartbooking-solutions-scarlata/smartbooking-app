package com.smartbooking.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.smartbooking.app.utils.SesionHelper;
import com.smartbooking.app.utils.TokenManager;

import com.google.android.material.appbar.MaterialToolbar;

public class PerfilActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        MaterialToolbar toolbar = findViewById(R.id.toolbarPerfil);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TokenManager tokenManager = new TokenManager(this);

        TextView tvNombre = findViewById(R.id.tvPerfilNombre);
        TextView tvRol = findViewById(R.id.tvPerfilRol);
        Button btnLogout = findViewById(R.id.btnPerfilLogout);

        tvNombre.setText(tokenManager.getNombre());
        tvRol.setText(tokenManager.getRol());

        btnLogout.setOnClickListener(v -> SesionHelper.cerrarSesion(this));
    }

        @Override
        public boolean onSupportNavigateUp() {
            finish();
            return true;
        }
}