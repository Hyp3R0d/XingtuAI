package com.xingtuai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xingtuai.common.enums.TaskStatusEnum;
import com.xingtuai.common.enums.TaskTypeEnum;
import com.xingtuai.dto.SubmitTaskDto;
import com.xingtuai.entity.AiTask;
import com.xingtuai.entity.WorkflowTemplate;
import com.xingtuai.endpoint.TaskWebSocketEndpoint;
import org.redisson.api.RLock;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Service
public class TaskSchedulerService {

    @Autowired
    private AiTaskService aiTaskService;
    
    @Autowired
    private WorkflowTemplateService workflowTemplateService;
    
    @Autowired
    private ComfyUIService comfyUIService;
    
    @Autowired
    private OllamaService ollamaService;
    
    @Autowired
    private RedissonClient redissonClient;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    @Qualifier("taskExecutor")
    private java.util.concurrent.Executor taskExecutor;
    
    @Value("${app.max-concurrent-tasks:3}")
    private int maxConcurrentTasks;
    
    private final ScheduledExecutorService scheduler = new ScheduledThreadPoolExecutor(1);
    
    @PostConstruct
    public void init() {
        // 启动定时任务检查队列
        scheduler.scheduleWithFixedDelay(this::processQueue, 0, 5, TimeUnit.SECONDS);
    }
    
    /**
     * 将任务添加到Redis队列中
     */
    public void addToQueue(Long taskId) {
        // 获取任务信息
        AiTask task = aiTaskService.getById(taskId);
        if (task == null) {
            return;
        }
        
        // 计算优先级分数（数值越小优先级越高）
        double priorityScore = calculatePriorityScore(task);
        
        // 添加到Redis ZSET队列
        RScoredSortedSet<Object> taskQueue = redissonClient.getScoredSortedSet("ai_task_queue");
        taskQueue.add(priorityScore, taskId);
        
        // 更新任务状态为排队中
        aiTaskService.updateTaskStatus(taskId, TaskStatusEnum.QUEUED.getCode());
        
        // 通过WebSocket通知用户任务已排队
        TaskWebSocketEndpoint.broadcastToUser(
            task.getUserId(),
            new TaskWebSocketEndpoint.TaskUpdateMessage(
                task.getUserId(),
                task.getTaskId(),
                TaskStatusEnum.QUEUED.getCode(),
                "任务已排队",
                null
            )
        );
    }
    
    /**
     * 计算任务优先级分数
     */
    private double calculatePriorityScore(AiTask task) {
        // 基础分数基于任务创建时间和优先级
        double baseScore = task.getCreateTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        
        // 根据优先级调整分数（0:低, 1:中, 2:高）
        // 高优先级任务分数更低，从而获得更高优先级
        int priorityAdjustment = (2 - task.getPriority()) * 1000000; // 高优先级减少1000000分
        
        return baseScore - priorityAdjustment;
    }
    
    /**
     * 处理队列中的任务
     */
    public void processQueue() {
        try {
            // 获取分布式锁防止多实例同时处理
            RLock lock = redissonClient.getLock("task_scheduler_lock");
            if (lock.tryLock(0, 10, TimeUnit.SECONDS)) {
                try {
                    // 获取当前运行中的任务数量
                    RScoredSortedSet<Object> runningTasks = redissonClient.getScoredSortedSet("ai_running_tasks");
                    int currentRunningCount = Math.toIntExact(runningTasks.size());
                    
                    // 如果当前运行任务数已达到最大并发数，则跳过本次处理
                    if (currentRunningCount >= maxConcurrentTasks) {
                        return;
                    }
                    
                    // 从队列中取出最高优先级的任务
                    RScoredSortedSet<Object> taskQueue = redissonClient.getScoredSortedSet("ai_task_queue");
                    Object taskIdObj = taskQueue.pollFirst();
                    
                    if (taskIdObj != null) {
                        Long taskId = Long.valueOf(taskIdObj.toString());
                        
                        // 将任务移到运行中集合
                        runningTasks.add(System.currentTimeMillis(), taskId);
                        
                        // 异步执行任务
                        CompletableFuture.runAsync(() -> executeTask(taskId), taskExecutor)
                            .whenComplete((result, throwable) -> {
                                // 任务完成后，从运行中集合移除
                                runningTasks.remove(taskId);
                                
                                // 更新任务状态为已完成
                                if (throwable != null) {
                                    System.err.println("执行任务时发生错误: " + throwable.getMessage());
                                }
                            });
                    }
                } finally {
                    lock.unlock();
                }
            }
        } catch (Exception e) {
            System.err.println("处理任务队列时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 执行AI任务
     */
    private void executeTask(Long taskId) {
        try {
            AiTask task = aiTaskService.getById(taskId);
            if (task == null) {
                return;
            }
            
            // 更新任务状态为运行中
            aiTaskService.updateTaskStatus(task.getId(), TaskStatusEnum.RUNNING.getCode());
            
            // 通过WebSocket通知用户任务开始执行
            TaskWebSocketEndpoint.broadcastToUser(
                task.getUserId(),
                new TaskWebSocketEndpoint.TaskUpdateMessage(
                    task.getUserId(),
                    task.getTaskId(),
                    TaskStatusEnum.RUNNING.getCode(),
                    "任务正在执行中...",
                    null
                )
            );
            
            // 解析任务参数
            SubmitTaskDto params = objectMapper.readValue(task.getParams(), SubmitTaskDto.class);
            
            // 使用Ollama增强提示词
            String enhancedPrompt = ollamaService.enhancePrompt(params.getPrompt());
            
            // 获取对应的工作流模板
            WorkflowTemplate template = workflowTemplateService.getActiveTemplate(task.getTaskType());
            if (template == null) {
                aiTaskService.updateTaskResult(task.getId(), null, "未找到对应的工作流模板");
                aiTaskService.updateTaskStatus(task.getId(), TaskStatusEnum.FAILED.getCode());
                
                // 通知用户任务失败
                TaskWebSocketEndpoint.broadcastToUser(
                    task.getUserId(),
                    new TaskWebSocketEndpoint.TaskUpdateMessage(
                        task.getUserId(),
                        task.getTaskId(),
                        TaskStatusEnum.FAILED.getCode(),
                        "未找到对应的工作流模板",
                        null
                    )
                );
                return;
            }
            
            // 准备工作流参数
            Map<String, Object> workflowInputs = prepareWorkflowInputs(params, enhancedPrompt);
            
            // 调用ComfyUI执行任务
            Map<String, Object> queueResponse = comfyUIService.queuePrompt(template, workflowInputs);
            if (queueResponse == null) {
                aiTaskService.updateTaskResult(task.getId(), null, "ComfyUI服务调用失败");
                aiTaskService.updateTaskStatus(task.getId(), TaskStatusEnum.FAILED.getCode());
                
                // 通知用户任务失败
                TaskWebSocketEndpoint.broadcastToUser(
                    task.getUserId(),
                    new TaskWebSocketEndpoint.TaskUpdateMessage(
                        task.getUserId(),
                        task.getTaskId(),
                        TaskStatusEnum.FAILED.getCode(),
                        "ComfyUI服务调用失败",
                        null
                    )
                );
                return;
            }
            
            // 获取任务ID
            Map<String, Object> promptInfo = (Map<String, Object>) queueResponse.get("prompt");
            String promptId = (String) promptInfo.get("prompt_id");
            
            // 模拟等待任务完成并获取结果
            // 在实际实现中，我们会轮询ComfyUI的API来检查任务状态
            Thread.sleep(10000); // 模拟任务执行时间
            
            // 模拟获取结果
            String resultUrl = "http://localhost:8080/results/" + UUID.randomUUID().toString() + ".jpg";
            
            // 更新任务结果
            aiTaskService.updateTaskResult(task.getId(), resultUrl, null);
            aiTaskService.updateTaskStatus(task.getId(), TaskStatusEnum.SUCCESS.getCode());
            
            // 通知用户任务完成
            TaskWebSocketEndpoint.broadcastToUser(
                task.getUserId(),
                new TaskWebSocketEndpoint.TaskUpdateMessage(
                    task.getUserId(),
                    task.getTaskId(),
                    TaskStatusEnum.SUCCESS.getCode(),
                    "任务已完成",
                    resultUrl
                )
            );
        } catch (Exception e) {
            System.err.println("执行任务时发生错误: " + e.getMessage());
            e.printStackTrace();
            
            try {
                AiTask task = aiTaskService.getById(taskId);
                if (task != null) {
                    aiTaskService.updateTaskResult(task.getId(), null, "任务执行失败: " + e.getMessage());
                    aiTaskService.updateTaskStatus(task.getId(), TaskStatusEnum.FAILED.getCode());
                    
                    // 通知用户任务失败
                    TaskWebSocketEndpoint.broadcastToUser(
                        task.getUserId(),
                        new TaskWebSocketEndpoint.TaskUpdateMessage(
                            task.getUserId(),
                            task.getTaskId(),
                            TaskStatusEnum.FAILED.getCode(),
                            "任务执行失败: " + e.getMessage(),
                            null
                        )
                    );
                }
            } catch (Exception ex) {
                System.err.println("更新任务失败状态时发生错误: " + ex.getMessage());
            }
        }
    }
    
    private Map<String, Object> prepareWorkflowInputs(SubmitTaskDto params, String enhancedPrompt) {
        // 根据任务类型准备不同的工作流输入参数
        switch (TaskTypeEnum.fromCode(params.getTaskType())) {
            case TEXT_TO_IMAGE:
                return Map.of(
                    "positive_prompt", enhancedPrompt,
                    "negative_prompt", params.getNegativePrompt(),
                    "width", params.getWidth() != null ? params.getWidth() : 512,
                    "height", params.getHeight() != null ? params.getHeight() : 512,
                    "steps", params.getSteps() != null ? params.getSteps() : 20,
                    "cfg_scale", params.getCfgScale() != null ? params.getCfgScale() : 7.0,
                    "seed", params.getSeed() != null ? params.getSeed() : -1
                );
            case IMAGE_TO_IMAGE:
                return Map.of(
                    "positive_prompt", enhancedPrompt,
                    "negative_prompt", params.getNegativePrompt(),
                    "image_url", params.getImageUrl(),
                    "width", params.getWidth() != null ? params.getWidth() : 512,
                    "height", params.getHeight() != null ? params.getHeight() : 512,
                    "steps", params.getSteps() != null ? params.getSteps() : 20,
                    "cfg_scale", params.getCfgScale() != null ? params.getCfgScale() : 7.0,
                    "seed", params.getSeed() != null ? params.getSeed() : -1
                );
            default:
                return Map.of(
                    "positive_prompt", enhancedPrompt,
                    "negative_prompt", params.getNegativePrompt(),
                    "width", params.getWidth() != null ? params.getWidth() : 512,
                    "height", params.getHeight() != null ? params.getHeight() : 512,
                    "steps", params.getSteps() != null ? params.getSteps() : 20,
                    "cfg_scale", params.getCfgScale() != null ? params.getCfgScale() : 7.0,
                    "seed", params.getSeed() != null ? params.getSeed() : -1
                );
        }
    }
}