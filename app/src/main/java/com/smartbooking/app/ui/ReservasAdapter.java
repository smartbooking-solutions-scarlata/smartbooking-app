package com.smartbooking.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smartbooking.app.R;
import com.smartbooking.app.data.model.Reserva;

import java.util.ArrayList;
import java.util.List;

public class ReservasAdapter extends RecyclerView.Adapter<ReservasAdapter.ReservaViewHolder> {

    public interface OnReservaClickListener {
        void onReservaClick(Reserva reserva);
    }

    private final List<Reserva> reservas = new ArrayList<>();
    private final boolean esAdmin;
    private final OnReservaClickListener listener;

    public ReservasAdapter(boolean esAdmin, OnReservaClickListener listener) {
        this.esAdmin = esAdmin;
        this.listener = listener;
    }

    public void setReservas(List<Reserva> nuevas) {
        reservas.clear();
        if (nuevas != null) {
            reservas.addAll(nuevas);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReservaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reserva, parent, false);
        return new ReservaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ReservaViewHolder holder, int position) {
        Reserva reserva = reservas.get(position);

        holder.tvFecha.setText(reserva.getFecha());
        holder.tvHorario.setText(recortar(reserva.getHoraInicio()) + " - " + recortar(reserva.getHoraFin()));

        String motivo = reserva.getMotivo();
        if (motivo == null || motivo.trim().isEmpty()) {
            holder.tvMotivo.setVisibility(View.GONE);
        } else {
            holder.tvMotivo.setVisibility(View.VISIBLE);
            holder.tvMotivo.setText(motivo);
        }

        if (esAdmin) {
            holder.tvUsuario.setVisibility(View.VISIBLE);
            holder.tvUsuario.setText(reserva.getUsuarioNombre());
        } else {
            holder.tvUsuario.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReservaClick(reserva);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reservas.size();
    }

    // Django suele mandar "10:00:00"; mostramos solo "10:00"
    private String recortar(String hora) {
        if (hora != null && hora.length() >= 5) {
            return hora.substring(0, 5);
        }
        return hora;
    }

    static class ReservaViewHolder extends RecyclerView.ViewHolder {
        final TextView tvFecha, tvHorario, tvMotivo, tvUsuario;

        ReservaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFecha = itemView.findViewById(R.id.tvItemFecha);
            tvHorario = itemView.findViewById(R.id.tvItemHorario);
            tvMotivo = itemView.findViewById(R.id.tvItemMotivo);
            tvUsuario = itemView.findViewById(R.id.tvItemUsuario);
        }
    }
}