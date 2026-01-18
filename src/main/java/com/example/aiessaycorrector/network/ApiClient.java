package com.example.aiessaycorrector.network;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String BASE_URL = "http://10.0.2.2:8080/api/"; // 本地测试地址
    private static Retrofit retrofit;

    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            // 1. 先构造一个定制超时的 OkHttpClient
            OkHttpClient client = new OkHttpClient.Builder()
                    // 建连超时
                    .connectTimeout(15, TimeUnit.SECONDS)
                    // 上传超时
                    .writeTimeout(60, TimeUnit.SECONDS)
                    // 下载超时（读响应）
                    .readTimeout(60, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static EssayService getEssayApiService() {
        return getRetrofitInstance().create(EssayService.class);
    }
}
