package com.xingtuai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xingtuai.entity.WorkflowTemplate;

import java.util.List;

public interface WorkflowTemplateService extends IService<WorkflowTemplate> {
    List<WorkflowTemplate> getByTaskType(Integer taskType);
    WorkflowTemplate getActiveTemplate(Integer taskType);
}