package com.smartbooking.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.smartbooking.app.data.api.ApiClient;
import com.smartbooking.app.data.model.Reserva;
import com.smartbooking.app.utils.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.content.Intent;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public class ReservaDetalleActivity extends AppCompatActivity {

    public static final String EXTRA_RESERVA = "reserva";

    private Reserva reserva;
    private Button btnCancelar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reserva_detalle);

        MaterialToolbar toolbar = findViewById(R.id.toolbarDetalle);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        reserva = (Reserva) getIntent().getSerializableExtra(EXTRA_RESERVA);
        if (reserva == null) {
            finish();
            return;
        }

        TextView tvFecha = findViewById(R.id.tvDetalleFecha);
        TextView tvHorario = findViewById(R.id.tvDetalleHorario);
        TextView tvMotivo = findViewById(R.id.tvDetalleMotivo);
        TextView tvUsuario = findViewById(R.id.tvDetalleUsuario);
        btnCancelar = findViewById(R.id.btnDetalleCancelar);

        tvFecha.setText(reserva.getFecha());
        tvHorario.setText(recortar(reserva.getHoraInicio()) + " - " + recortar(reserva.getHoraFin()));

        String motivo = reserva.getMotivo();
        if (motivo == null || motivo.trim().isEmpty()) {
            tvMotivo.setText(R.string.detalle_sin_motivo);
        } else {
            tvMotivo.setText(motivo);
        }

        TokenManager tokenManager = new TokenManager(this);
        if ("administrador".equals(tokenManager.getRol())) {
            tvUsuario.setVisibility(android.view.View.VISIBLE);
            tvUsuario.setText(reserva.getUsuarioNombre());
        }

        btnCancelar.setOnClickListener(v -> confirmarCancelacion());

        Button btnEditar = findViewById(R.id.btnDetalleEditar);
        btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(ReservaDetalleActivity.this, ReservaFormActivity.class);
            intent.putExtra(ReservaFormActivity.EXTRA_RESERVA, reserva);
            formLauncher.launch(intent);
        });
    }


    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void confirmarCancelacion() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.cancelar_dialogo_titulo)
                .setMessage(R.string.cancelar_dialogo_mensaje)
                .setPositiveButton(R.string.cancelar_dialogo_si, (d, w) -> cancelarReserva())
                .setNegativeButton(R.string.cancelar_dialogo_no, null)
                .show();
    }

    private void cancelarReserva() {
        btnCancelar.setEnabled(false);

        ApiClient.getService(this).eliminarReserva(reserva.getIdReserva())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(ReservaDetalleActivity.this,
                                    R.string.cancelar_exito, Toast.LENGTH_LONG).show();
                            setResult(RESULT_OK);
                            finish();
                        } else if (response.code() == 404) {
                            btnCancelar.setEnabled(true);
                            Toast.makeText(ReservaDetalleActivity.this,
                                    R.string.cancelar_error_404, Toast.LENGTH_LONG).show();
                        } else {
                            btnCancelar.setEnabled(true);
                            Toast.makeText(ReservaDetalleActivity.this,
                                    R.string.cancelar_error_servidor, Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        btnCancelar.setEnabled(true);
                        Toast.makeText(ReservaDetalleActivity.this,
                                R.string.cancelar_error_red, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String recortar(String hora) {
        if (hora != null && hora.length() >= 5) {
            return hora.substring(0, 5);
        }
        return hora;
    }

    private final ActivityResultLauncher<Intent> formLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    setResult(RESULT_OK);
                    finish();
                }
            });
}