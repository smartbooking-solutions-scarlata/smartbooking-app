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

import com.smartbooking.app.data.api.ApiClient;
import com.smartbooking.app.data.model.Reserva;
import com.smartbooking.app.ui.ReservasAdapter;
import com.smartbooking.app.utils.TokenManager;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.google.android.material.appbar.MaterialToolbar;
import android.content.Intent;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public class ReservasActivity extends AppCompatActivity {

    private RecyclerView rvReservas;
    private ProgressBar pbReservas;
    private TextView tvVacio;
    private LinearLayout llError;
    private TextView tvError;
    private Button btnReintentar;
    private ReservasAdapter adapter;

    private final ActivityResultLauncher<Intent> detalleLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    cargarReservas();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservas);

        MaterialToolbar toolbar = findViewById(R.id.toolbarReservas);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TokenManager tokenManager = new TokenManager(this);
        boolean esAdmin = "administrador".equals(tokenManager.getRol());

        rvReservas = findViewById(R.id.rvReservas);
        pbReservas = findViewById(R.id.pbReservas);
        tvVacio = findViewById(R.id.tvReservasVacio);
        llError = findViewById(R.id.llReservasError);
        tvError = findViewById(R.id.tvReservasError);
        btnReintentar = findViewById(R.id.btnReservasReintentar);

        adapter = new ReservasAdapter(esAdmin, reserva -> {
            Intent intent = new Intent(ReservasActivity.this, ReservaDetalleActivity.class);
            intent.putExtra(ReservaDetalleActivity.EXTRA_RESERVA, reserva);
            detalleLauncher.launch(intent);
        });
        rvReservas.setLayoutManager(new LinearLayoutManager(this));
        rvReservas.setAdapter(adapter);

        btnReintentar.setOnClickListener(v -> cargarReservas());

        Button btnNueva = findViewById(R.id.btnNuevaReserva);
        btnNueva.setOnClickListener(v ->
                detalleLauncher.launch(new Intent(ReservasActivity.this, ReservaFormActivity.class)));

        cargarReservas();
    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
    private void cargarReservas() {
        mostrarSolo(pbReservas);

        ApiClient.getService(this).listarReservas()
                .enqueue(new Callback<List<Reserva>>() {
                    @Override
                    public void onResponse(Call<List<Reserva>> call, Response<List<Reserva>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Reserva> lista = response.body();
                            if (lista.isEmpty()) {
                                mostrarSolo(tvVacio);
                            } else {
                                adapter.setReservas(lista);
                                mostrarSolo(rvReservas);
                            }
                        } else if (response.code() == 403) {
                            mostrarError(R.string.reservas_error_permiso, false);
                        } else {
                            mostrarError(R.string.reservas_error_servidor, true);
                        }
                    }
                    @Override
                    public void onFailure(Call<List<Reserva>> call, Throwable t) {
                        mostrarError(R.string.reservas_error_red, true);
                    }
                });
    }
    private void mostrarError(int idTexto, boolean permitirReintentar) {
        tvError.setText(idTexto);
        btnReintentar.setVisibility(permitirReintentar ? View.VISIBLE : View.GONE);
        mostrarSolo(llError);
    }
    private void mostrarSolo(View visible) {
        rvReservas.setVisibility(View.GONE);
        pbReservas.setVisibility(View.GONE);
        tvVacio.setVisibility(View.GONE);
        llError.setVisibility(View.GONE);
        visible.setVisibility(View.VISIBLE);
    }
}