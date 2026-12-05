package com.smartbooking.app.data.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Reserva implements Serializable {
    @SerializedName("id_reserva")
    private int idReserva;
    @SerializedName("id_usuario")
    private int idUsuario;
    @SerializedName("usuario_nombre")
    private String usuarioNombre;
    private String fecha;
    @SerializedName("hora_inicio")
    private String horaInicio;
    @SerializedName("hora_fin")
    private String horaFin;
    private String motivo;

    public int getIdReserva() { return idReserva; }
    public int getIdUsuario() { return idUsuario; }
    public String getUsuarioNombre() { return usuarioNombre; }
    public String getFecha() { return fecha; }
    public String getHoraInicio() { return horaInicio; }
    public String getHoraFin() { return horaFin; }
    public String getMotivo() { return motivo; }
}