package com.smartbooking.app.utils;

import android.app.Activity;
import android.content.Intent;

import com.smartbooking.app.LoginActivity;
import com.smartbooking.app.data.api.ApiClient;
import com.smartbooking.app.data.model.LogoutRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SesionHelper {

    public static void cerrarSesion(final Activity activity) {
        final TokenManager tokenManager = new TokenManager(activity);
        String refresh = tokenManager.getRefresh();

        if (refresh == null || refresh.isEmpty()) {
            irALogin(activity, tokenManager);
            return;
        }

        ApiClient.getService(activity).logout(new LogoutRequest(refresh))
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        irALogin(activity, tokenManager);
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        irALogin(activity, tokenManager);
                    }
                });
    }

    private static void irALogin(Activity activity, TokenManager tokenManager) {
        tokenManager.borrarSesion();
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}