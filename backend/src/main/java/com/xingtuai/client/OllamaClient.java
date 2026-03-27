package com.xingtuai.client;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

import java.util.Map;

public interface OllamaClient {
    
    @POST("/api/generate")
    Call<Map<String, Object>> generate(@Body Map<String, Object> request);
}