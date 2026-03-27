package com.xingtuai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xingtuai.client.OllamaClient;
import okhttp3.OkHttpClient;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class OllamaService {
    
    private OllamaClient client;
    private ObjectMapper objectMapper;
    
    @Value("${ollama.url:http://localhost:11434}")
    private String baseUrl;
    
    @Value("${ollama.mock-mode:true}")
    private boolean mockMode;
    
    @Value("${ollama.model:qwen2}")
    private String model;
    
    public OllamaService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        
        if (!mockMode) {
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(120, TimeUnit.SECONDS)
                    .writeTimeout(120, TimeUnit.SECONDS)
                    .build();
                    
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
                    
            this.client = retrofit.create(OllamaClient.class);
        }
    }
    
    public String enhancePrompt(String prompt) {
        if (mockMode) {
            return mockEnhancePrompt(prompt);
        }
        
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("model", model);
            request.put("prompt", "请优化以下AI绘画提示词，使其更具体、更有表现力：'" + prompt + "'。返回优化后的提示词，不需要其他解释。");
            request.put("stream", false);
            
            Response<Map<String, Object>> response = client.generate(request).execute();
            if (response.isSuccessful()) {
                Map<String, Object> result = response.body();
                if (result != null && result.containsKey("response")) {
                    return result.get("response").toString();
                }
            } else {
                System.err.println("Failed to enhance prompt: " + response.code() + " " + response.message());
            }
        } catch (Exception e) {
            System.err.println("Error enhancing prompt: " + e.getMessage());
            e.printStackTrace();
        }
        
        // 如果调用失败，返回原始提示词
        return prompt;
    }
    
    private String mockEnhancePrompt(String prompt) {
        // 简单的mock实现，返回原提示词加上一些修饰
        return prompt + " (enhanced by AI)";
    }
}