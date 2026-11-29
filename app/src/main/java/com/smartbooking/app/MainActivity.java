package com.smartbooking.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.smartbooking.app.utils.SesionHelper;
import com.smartbooking.app.utils.TokenManager;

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
            tvBienvenida.setText(getString(R.string.bienvenida) + ", " + nombre);
        }

        btnLogout.setOnClickListener(v -> SesionHelper.cerrarSesion(this));
    }
}




