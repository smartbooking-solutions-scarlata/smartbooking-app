package com.smartbooking.app;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class ContactoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacto);

        MaterialToolbar toolbar = findViewById(R.id.toolbarContacto);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        Button btnMail = findViewById(R.id.btnContactoMail);
        Button btnTel = findViewById(R.id.btnContactoTel);
        Button btnMapa = findViewById(R.id.btnContactoMapa);

        btnMail.setOnClickListener(v -> abrir(new Intent(Intent.ACTION_SENDTO,
                Uri.parse("mailto:" + getString(R.string.contacto_email)))));

        btnTel.setOnClickListener(v -> abrir(new Intent(Intent.ACTION_DIAL,
                Uri.parse("tel:" + getString(R.string.contacto_telefono_uri)))));

        btnMapa.setOnClickListener(v -> abrir(new Intent(Intent.ACTION_VIEW,
                Uri.parse("geo:0,0?q=" + Uri.encode(getString(R.string.contacto_ubicacion))))));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void abrir(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.contacto_error_app, Toast.LENGTH_SHORT).show();
        }
    }
}