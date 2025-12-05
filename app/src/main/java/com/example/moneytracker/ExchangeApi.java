package com.example.moneytracker;
import com.example.moneytracker.ExchangeResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface ExchangeApi {
    @GET("v4/latest/{base}")
    Call<ExchangeResponse> getLatestRates(@Path("base") String base);
}