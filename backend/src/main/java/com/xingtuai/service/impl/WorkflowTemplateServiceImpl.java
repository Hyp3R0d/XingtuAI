package com.xingtuai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xingtuai.entity.WorkflowTemplate;
import com.xingtuai.mapper.WorkflowTemplateMapper;
import com.xingtuai.service.WorkflowTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkflowTemplateServiceImpl extends ServiceImpl<WorkflowTemplateMapper, WorkflowTemplate> 
    implements WorkflowTemplateService {

    @Autowired
    private WorkflowTemplateMapper workflowTemplateMapper;
    
    @Override
    public List<WorkflowTemplate> getByTaskType(Integer taskType) {
        LambdaQueryWrapper<WorkflowTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkflowTemplate::getTaskType, taskType);
        wrapper.eq(WorkflowTemplate::getStatus, 1); // 只获取启用的模板
        return workflowTemplateMapper.selectList(wrapper);
    }
    
    @Override
    public WorkflowTemplate getActiveTemplate(Integer taskType) {
        LambdaQueryWrapper<WorkflowTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkflowTemplate::getTaskType, taskType);
        wrapper.eq(WorkflowTemplate::getStatus, 1); // 只获取启用的模板
        wrapper.orderByDesc(WorkflowTemplate::getId); // 获取最新的
        return workflowTemplateMapper.selectOne(wrapper);
    }
}