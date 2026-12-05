package com.smartbooking.app.data.api;

import android.content.Context;
import android.content.Intent;

import com.smartbooking.app.BuildConfig;
import com.smartbooking.app.LoginActivity;
import com.smartbooking.app.data.model.RefreshRequest;
import com.smartbooking.app.data.model.RefreshResponse;
import com.smartbooking.app.utils.TokenManager;

import java.io.IOException;

import okhttp3.Authenticator;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.Route;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class TokenAuthenticator implements Authenticator {

    private final Context context;
    private final TokenManager tokenManager;
    private final ApiService refreshService;

    public TokenAuthenticator(Context appContext, TokenManager tokenManager) {
        this.context = appContext;
        this.tokenManager = tokenManager;
        // Cliente aparte, sin Authenticator ni Bearer: evita el bucle de 401
        this.refreshService = new Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(new OkHttpClient())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);
    }

    @Override
    public synchronized Request authenticate(Route route, Response response) throws IOException {
        String usado = response.request().header("Authorization");
        // Pedido sin Bearer (login, registro): un 401 ahí no se arregla renovando
        if (usado == null) return null;
        // Ya reintentamos una vez y volvió a fallar
        if (response.priorResponse() != null) return null;

        // Otro pedido ya renovó mientras esperábamos
        String actual = tokenManager.getAccess();
        if (actual != null && !usado.equals("Bearer " + actual)) {
            return conToken(response, actual);
        }

        String refresh = tokenManager.getRefresh();
        if (refresh == null || refresh.isEmpty()) {
            cerrarSesion();
            return null;
        }

        retrofit2.Response<RefreshResponse> r =
                refreshService.refresh(new RefreshRequest(refresh)).execute();

        if (r.isSuccessful() && r.body() != null) {
            RefreshResponse nuevo = r.body();
            tokenManager.actualizarTokens(nuevo.getAccess(), nuevo.getRefresh());
            return conToken(response, nuevo.getAccess());
        }

        cerrarSesion();
        return null;
    }

    private Request conToken(Response response, String access) {
        return response.request().newBuilder()
                .header("Authorization", "Bearer " + access)
                .build();
    }

    private void cerrarSesion() {
        tokenManager.borrarSesion();
        Intent i = new Intent(context, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(i);
    }
}