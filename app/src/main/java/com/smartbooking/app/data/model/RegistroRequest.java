package com.smartbooking.app.data.model;

import com.google.gson.annotations.SerializedName;

public class RegistroRequest {
    private final String nombre;
    private final String apellido;
    private final String email;
    private final String password;

    @SerializedName("password_confirm")
    private final String passwordConfirm;

    public RegistroRequest(String nombre, String apellido, String email,
                           String password, String passwordConfirm) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.password = password;
        this.passwordConfirm = passwordConfirm;
    }
}