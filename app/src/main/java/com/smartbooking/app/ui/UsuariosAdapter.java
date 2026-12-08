package com.smartbooking.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smartbooking.app.R;
import com.smartbooking.app.data.model.Usuario;

import java.util.ArrayList;
import java.util.List;

public class UsuariosAdapter extends RecyclerView.Adapter<UsuariosAdapter.UsuarioViewHolder> {

    private final List<Usuario> usuarios = new ArrayList<>();

    public void setUsuarios(List<Usuario> nuevos) {
        usuarios.clear();
        if (nuevos != null) {
            usuarios.addAll(nuevos);
        }
        notifyDataSetChanged();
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
    }

    @Override
    public int getItemCount() {
        return usuarios.size();
    }

    static class UsuarioViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNombre, tvEmail, tvRol;

        UsuarioViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvUsuarioNombre);
            tvEmail = itemView.findViewById(R.id.tvUsuarioEmail);
            tvRol = itemView.findViewById(R.id.tvUsuarioRol);
        }
    }
}