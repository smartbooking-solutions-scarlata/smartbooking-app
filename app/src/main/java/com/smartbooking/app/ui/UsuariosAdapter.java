package com.smartbooking.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smartbooking.app.R;
import com.smartbooking.app.data.model.Usuario;

import java.util.ArrayList;
import java.util.List;

public class UsuariosAdapter extends RecyclerView.Adapter<UsuariosAdapter.UsuarioViewHolder> {

    public interface OnCambiarEstadoListener {
        void onCambiarEstado(Usuario usuario);
    }

    private final List<Usuario> usuarios = new ArrayList<>();
    private final int idPropio;
    private final OnCambiarEstadoListener listener;

    public UsuariosAdapter(int idPropio, OnCambiarEstadoListener listener) {
        this.idPropio = idPropio;
        this.listener = listener;
    }

    public void setUsuarios(List<Usuario> nuevos) {
        usuarios.clear();
        if (nuevos != null) {
            usuarios.addAll(nuevos);
        }
        notifyDataSetChanged();
    }

    public void reemplazarUsuario(Usuario actualizado) {
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).getIdUsuario() == actualizado.getIdUsuario()) {
                usuarios.set(i, actualizado);
                notifyItemChanged(i);
                return;
            }
        }
    }

    @NonNull
    @Override
    public UsuarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_usuario, parent, false);
        return new UsuarioViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull UsuarioViewHolder holder, int position) {
        Usuario u = usuarios.get(position);
        holder.tvNombre.setText(u.getNombre() + " " + u.getApellido());
        holder.tvEmail.setText(u.getEmail());
        holder.tvRol.setText(holder.itemView.getContext()
                .getString(R.string.usuarios_rol, u.getRol()));

        holder.tvEstado.setText(u.isActivo()
                ? R.string.usuarios_estado_activo
                : R.string.usuarios_estado_inactivo);
        holder.btnEstado.setText(u.isActivo()
                ? R.string.usuarios_desactivar
                : R.string.usuarios_activar);

        boolean esPropio = u.getIdUsuario() == idPropio;
        holder.btnEstado.setEnabled(!esPropio);
        holder.btnEstado.setOnClickListener(v -> listener.onCambiarEstado(u));
    }

    @Override
    public int getItemCount() {
        return usuarios.size();
    }

    static class UsuarioViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNombre, tvEmail, tvRol, tvEstado;
        final Button btnEstado;

        UsuarioViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvUsuarioNombre);
            tvEmail = itemView.findViewById(R.id.tvUsuarioEmail);
            tvRol = itemView.findViewById(R.id.tvUsuarioRol);
            tvEstado = itemView.findViewById(R.id.tvUsuarioEstado);
            btnEstado = itemView.findViewById(R.id.btnUsuarioEstado);
        }
    }
}