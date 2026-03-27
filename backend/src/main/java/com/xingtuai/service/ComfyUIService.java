package com.xingtuai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xingtuai.client.ComfyUIClient;
import com.xingtuai.entity.WorkflowTemplate;
import com.xingtuai.service.impl.WorkflowTemplateServiceImpl;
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
public class ComfyUIService {
    
    private ComfyUIClient client;
    private ObjectMapper objectMapper;
    private WorkflowTemplateServiceImpl workflowTemplateService;
    
    @Value("${comfyui.url:http://localhost:8188}")
    private String baseUrl;
    
    @Value("${comfyui.mock-mode:true}")
    private boolean mockMode;
    
    public ComfyUIService(ObjectMapper objectMapper, WorkflowTemplateServiceImpl workflowTemplateService) {
        this.objectMapper = objectMapper;
        this.workflowTemplateService = workflowTemplateService;
        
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
                    
            this.client = retrofit.create(ComfyUIClient.class);
        }
    }
    
    public Map<String, Object> queuePrompt(WorkflowTemplate template, Map<String, Object> inputs) {
        if (mockMode) {
            return mockQueuePrompt(template, inputs);
        }
        
        try {
            // 注入参数到工作流
            String workflowJson = template.getTemplateJson();
            Map<String, Object> workflow = objectMapper.readValue(workflowJson, Map.class);
            
            // 更新工作流参数
            updateWorkflowParameters(workflow, inputs);
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("prompt", workflow);
            requestBody.put("client_id", "xingtuai-" + System.currentTimeMillis());
            
            Response<Map<String, Object>> response = client.queuePrompt(requestBody).execute();
            if (response.isSuccessful()) {
                return response.body();
            } else {
                System.err.println("Failed to queue prompt: " + response.code() + " " + response.message());
                return null;
            }
        } catch (Exception e) {
            System.err.println("Error queuing prompt: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    private Map<String, Object> mockQueuePrompt(WorkflowTemplate template, Map<String, Object> inputs) {
        // Mock implementation that simulates a successful prompt queue
        Map<String, Object> response = new HashMap<>();
        Map<String, Object> result = new HashMap<>();
        result.put("prompt_id", "mock-" + System.currentTimeMillis());
        result.put("number", 1);
        result.put("node_errors", new HashMap<>());
        response.put("prompt", result);
        return response;
    }
    
    public Map<String, Object> getHistory(String promptId) {
        if (mockMode) {
            return mockGetHistory(promptId);
        }
        
        try {
            Response<Map<String, Object>> response = client.getHistory(promptId).execute();
            if (response.isSuccessful()) {
                return response.body();
            } else {
                System.err.println("Failed to get history: " + response.code() + " " + response.message());
                return null;
            }
        } catch (Exception e) {
            System.err.println("Error getting history: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    private Map<String, Object> mockGetHistory(String promptId) {
        // Mock implementation that simulates history retrieval
        Map<String, Object> response = new HashMap<>();
        Map<String, Object> historyItem = new HashMap<>();
        
        Map<String, Object> outputs = new HashMap<>();
        Map<String, Object> outputInfo = new HashMap<>();
        outputInfo.put("images", new String[]{"mock_result_" + System.currentTimeMillis() + ".jpg"});
        outputs.put("0", outputInfo);
        
        historyItem.put("outputs", outputs);
        historyItem.put("status", new HashMap<String, Object>() {{
            put("status_str", "success");
        }});
        
        response.put(promptId, historyItem);
        return response;
    }
    
    private void updateWorkflowParameters(Map<String, Object> workflow, Map<String, Object> inputs) {
        // 根据具体的节点类型更新参数
        for (Map.Entry<String, Object> entry : workflow.entrySet()) {
            Object nodeObj = entry.getValue();
            if (nodeObj instanceof Map) {
                Map<String, Object> node = (Map<String, Object>) nodeObj;
                Object classType = node.get("class_type");
                
                if (classType != null) {
                    if ("CLIPTextEncode".equals(classType.toString())) {
                        // 更新文本编码节点
                        Map<String, Object> inputsNode = (Map<String, Object>) node.get("inputs");
                        if (inputsNode != null) {
                            if (inputs.containsKey("positive_prompt")) {
                                inputsNode.put("text", inputs.get("positive_prompt"));
                            }
                            if (inputs.containsKey("negative_prompt")) {
                                inputsNode.put("text", inputs.get("negative_prompt")); // This would need to be in separate nodes
                            }
                        }
                    } else if ("EmptyLatentImage".equals(classType.toString())) {
                        // 更新图像尺寸参数
                        Map<String, Object> inputsNode = (Map<String, Object>) node.get("inputs");
                        if (inputsNode != null) {
                            if (inputs.containsKey("width")) {
                                inputsNode.put("width", inputs.get("width"));
                            }
                            if (inputs.containsKey("height")) {
                                inputsNode.put("height", inputs.get("height"));
                            }
                        }
                    } else if ("KSampler".equals(classType.toString())) {
                        // 更新采样参数
                        Map<String, Object> inputsNode = (Map<String, Object>) node.get("inputs");
                        if (inputsNode != null) {
                            if (inputs.containsKey("steps")) {
                                inputsNode.put("steps", inputs.get("steps"));
                            }
                            if (inputs.containsKey("cfg_scale")) {
                                inputsNode.put("cfg", inputs.get("cfg_scale"));
                            }
                            if (inputs.containsKey("seed")) {
                                inputsNode.put("seed", inputs.get("seed"));
                            }
                        }
                    }
                }
            }
        }
    }
}