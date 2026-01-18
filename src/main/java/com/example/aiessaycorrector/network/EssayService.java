package com.example.aiessaycorrector.network;

import com.example.aiessaycorrector.model.ApiResponse;
import com.example.aiessaycorrector.model.CorrectionResult;
import com.example.aiessaycorrector.model.Essay;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface EssayService {

    @POST("essays/correct")
    Call<ApiResponse<CorrectionResult>> correctEssay(@Body Essay essay);

    @POST("essays/save")
    Call<ApiResponse<Long>> saveEssay(@Body Essay essay);

    @GET("essays/history")
    Call<List<Essay>> getEssayHistory();
}
