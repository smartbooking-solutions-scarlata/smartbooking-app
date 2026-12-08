package com.smartbooking.app.data.api;

import com.smartbooking.app.data.model.LoginRequest;
import com.smartbooking.app.data.model.LoginResponse;
import com.smartbooking.app.data.model.LogoutRequest;
import com.smartbooking.app.data.model.RefreshRequest;
import com.smartbooking.app.data.model.RefreshResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import com.smartbooking.app.data.model.RegistroRequest;
import com.smartbooking.app.data.model.Reserva;
import java.util.List;
import retrofit2.http.GET;
import retrofit2.http.DELETE;
import retrofit2.http.Path;
import retrofit2.http.PUT;
import com.smartbooking.app.data.model.ReservaRequest;
import com.smartbooking.app.data.model.Usuario;
import com.smartbooking.app.data.model.UsuarioActivoRequest;

import retrofit2.http.PATCH;

public interface ApiService {

    @POST("api/auth/login/")
    Call<LoginResponse> login(@Body LoginRequest body);

    @POST("api/auth/logout/")
    Call<Void> logout(@Body LogoutRequest body);
    @POST("api/auth/register/")
    Call<Void> registro(@Body RegistroRequest body);

    @POST("api/auth/refresh/")
    Call<RefreshResponse> refresh(@Body RefreshRequest body);

    @GET("api/reservas/")
    Call<List<Reserva>> listarReservas();

    @DELETE("api/reservas/{id}/")
    Call<Void> eliminarReserva(@Path("id") int id);

    @POST("api/reservas/")
    Call<Reserva> crearReserva(@Body ReservaRequest body);

    @PUT("api/reservas/{id}/")
    Call<Reserva> actualizarReserva(@Path("id") int id, @Body ReservaRequest body);

    @GET("api/usuarios/")
    Call<List<Usuario>> listarUsuarios();

    @PATCH("api/usuarios/{id}/")
    Call<Usuario> actualizarUsuario(@Path("id") int id, @Body UsuarioActivoRequest body);
}