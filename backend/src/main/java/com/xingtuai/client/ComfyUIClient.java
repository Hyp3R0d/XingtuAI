package com.xingtuai.client;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

import java.util.Map;

public interface ComfyUIClient {
    
    @GET("/queue")
    Call<Map<String, Object>> getQueue();
    
    @POST("/prompt")
    Call<Map<String, Object>> queuePrompt(@Body Map<String, Object> prompt);
    
    @GET("/history/{promptId}")
    Call<Map<String, Object>> getHistory(@Path("promptId") String promptId);
    
    @POST("/interrupt")
    Call<Void> interrupt();
    
    @POST("/queue")
    Call<Void> clearQueue();
}