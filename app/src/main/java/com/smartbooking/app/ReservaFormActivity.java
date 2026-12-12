package com.smartbooking.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.smartbooking.app.data.api.ApiClient;
import com.smartbooking.app.data.model.Reserva;
import com.smartbooking.app.data.model.ReservaRequest;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import android.app.TimePickerDialog;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReservaFormActivity extends AppCompatActivity {

    public static final String EXTRA_RESERVA = "reserva";

    private TextInputLayout tilFecha, tilHoraInicio, tilHoraFin, tilMotivo;
    private TextInputEditText etFecha, etHoraInicio, etHoraFin, etMotivo;
    private Button btnGuardar;
    private Reserva reservaEditar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reserva_form);

        MaterialToolbar toolbar = findViewById(R.id.toolbarForm);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tilFecha = findViewById(R.id.tilFecha);
        tilHoraInicio = findViewById(R.id.tilHoraInicio);
        tilHoraFin = findViewById(R.id.tilHoraFin);
        tilMotivo = findViewById(R.id.tilMotivo);
        etFecha = findViewById(R.id.etFecha);
        etHoraInicio = findViewById(R.id.etHoraInicio);
        etHoraFin = findViewById(R.id.etHoraFin);
        etMotivo = findViewById(R.id.etMotivo);
        btnGuardar = findViewById(R.id.btnGuardar);

        reservaEditar = (Reserva) getIntent().getSerializableExtra(EXTRA_RESERVA);
        if (reservaEditar != null) {
            toolbar.setTitle(R.string.form_titulo_editar);
            etFecha.setText(reservaEditar.getFecha());
            etHoraInicio.setText(recortar(reservaEditar.getHoraInicio()));
            etHoraFin.setText(recortar(reservaEditar.getHoraFin()));
            etMotivo.setText(reservaEditar.getMotivo());
        }

        etFecha.setOnClickListener(v -> elegirFecha());
        etHoraInicio.setOnClickListener(v -> elegirHora(etHoraInicio));
        etHoraFin.setOnClickListener(v -> elegirHora(etHoraFin));
        btnGuardar.setOnClickListener(v -> intentarGuardar());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void elegirFecha() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker().build();
        picker.addOnPositiveButtonClickListener(sel -> {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            f.setTimeZone(TimeZone.getTimeZone("UTC"));
            etFecha.setText(f.format(new Date(sel)));
            tilFecha.setError(null);
        });
        picker.show(getSupportFragmentManager(), "fecha");
    }

    private void elegirHora(TextInputEditText destino) {
        new TimePickerDialog(this, (view, h, m) -> {
            destino.setText(String.format(Locale.US, "%02d:%02d", h, m));
            tilHoraInicio.setError(null);
            tilHoraFin.setError(null);
        }, 9, 0, true).show();
    }

    private boolean validar() {
        tilFecha.setError(null);
        tilHoraInicio.setError(null);
        tilHoraFin.setError(null);
        boolean ok = true;

        String fecha = textoDe(etFecha);
        String ini = textoDe(etHoraInicio);
        String fin = textoDe(etHoraFin);

        if (fecha.isEmpty()) {
            tilFecha.setError(getString(R.string.form_error_fecha_vacia));
            ok = false;
        }
        if (ini.isEmpty()) {
            tilHoraInicio.setError(getString(R.string.form_error_hora_inicio_vacia));
            ok = false;
        }
        if (fin.isEmpty()) {
            tilHoraFin.setError(getString(R.string.form_error_hora_fin_vacia));
            ok = false;
        } else if (!ini.isEmpty() && fin.compareTo(ini) <= 0) {
            tilHoraFin.setError(getString(R.string.form_error_fin_anterior));
            ok = false;
        }
        return ok;
    }

    private void intentarGuardar() {
        if (!validar()) {
            return;
        }
        btnGuardar.setEnabled(false);

        ReservaRequest body = new ReservaRequest(
                textoDe(etFecha), textoDe(etHoraInicio), textoDe(etHoraFin), textoDe(etMotivo));

        Call<Reserva> call = (reservaEditar == null)
                ? ApiClient.getService(this).crearReserva(body)
                : ApiClient.getService(this).actualizarReserva(reservaEditar.getIdReserva(), body);

        call.enqueue(new Callback<Reserva>() {
            @Override
            public void onResponse(Call<Reserva> call, Response<Reserva> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ReservaFormActivity.this,
                            reservaEditar == null ? R.string.form_exito_alta : R.string.form_exito_edicion,
                            Toast.LENGTH_LONG).show();
                    setResult(RESULT_OK);
                    finish();
                    return;
                }
                btnGuardar.setEnabled(true);
                if (response.code() == 400) {
                    mostrarErrores400(response);
                } else if (response.code() == 404) {
                    Toast.makeText(ReservaFormActivity.this,
                            R.string.form_error_404, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(ReservaFormActivity.this,
                            R.string.form_error_servidor, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Reserva> call, Throwable t) {
                btnGuardar.setEnabled(true);
                Toast.makeText(ReservaFormActivity.this,
                        R.string.form_error_red, Toast.LENGTH_LONG).show();
            }
        });
    }

    // RN02 llega bajo "fecha" (lista), RN03 bajo "hora_fin" (lista), RN01 bajo "detail" (texto)
    private void mostrarErrores400(Response<Reserva> response) {
        try {
            if (response.errorBody() == null) {
                Toast.makeText(this, R.string.form_error_servidor, Toast.LENGTH_LONG).show();
                return;
            }
            JSONObject json = new JSONObject(response.errorBody().string());
            boolean mostrado = false;
            if (json.has("fecha")) {
                tilFecha.setError(primerMensaje(json.get("fecha")));
                mostrado = true;
            }
            if (json.has("hora_inicio")) {
                tilHoraInicio.setError(primerMensaje(json.get("hora_inicio")));
                mostrado = true;
            }
            if (json.has("hora_fin")) {
                tilHoraFin.setError(primerMensaje(json.get("hora_fin")));
                mostrado = true;
            }
            if (json.has("detail")) {
                Toast.makeText(this, primerMensaje(json.get("detail")), Toast.LENGTH_LONG).show();
                mostrado = true;
            }
            if (!mostrado) {
                Toast.makeText(this, R.string.form_error_servidor, Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, R.string.form_error_servidor, Toast.LENGTH_LONG).show();
        }
    }

    private String primerMensaje(Object valor) throws Exception {
        if (valor instanceof org.json.JSONArray) {
            return ((org.json.JSONArray) valor).getString(0);
        }
        return String.valueOf(valor);
    }

    private String textoDe(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private String recortar(String hora) {
        if (hora != null && hora.length() >= 5) {
            return hora.substring(0, 5);
        }
        return hora;
    }
}