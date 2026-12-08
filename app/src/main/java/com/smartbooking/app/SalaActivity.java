package com.smartbooking.app;

import android.net.Uri;
import android.os.Bundle;
import android.widget.MediaController;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class SalaActivity extends AppCompatActivity {

    private VideoView vvSala;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sala);

        MaterialToolbar toolbar = findViewById(R.id.toolbarSala);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        vvSala = findViewById(R.id.vvSala);
        MediaController controles = new MediaController(this);
        controles.setAnchorView(vvSala);
        vvSala.setMediaController(controles);
        vvSala.setVideoURI(Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.sala_video));
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (vvSala != null && vvSala.isPlaying()) {
            vvSala.pause();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}