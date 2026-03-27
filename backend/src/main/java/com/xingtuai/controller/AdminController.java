package com.xingtuai.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xingtuai.common.Result;
import com.xingtuai.entity.User;
import com.xingtuai.entity.UserPointsRecord;
import com.xingtuai.mapper.UserPointsRecordMapper;
import com.xingtuai.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private UserPointsRecordMapper userPointsRecordMapper;
    
    @GetMapping("/users")
    public Result getUsers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<User> pager = new Page<>(page, size);
        Page<User> resultPage = userService.page(pager);
        return Result.success(resultPage.getRecords());
    }
    
    @PutMapping("/users/{userId}/points")
    public Result updateUserPoints(
            @PathVariable Long userId,
            @RequestParam Integer points,
            @RequestParam Boolean isAdd) {
        boolean success = userService.updateUserPoints(userId, points, isAdd);
        if (!success) {
            return Result.error("更新积分失败");
        }
        return Result.success("积分更新成功");
    }
    
    @GetMapping("/points-records")
    public Result getPointsRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<UserPointsRecord> pager = new Page<>(page, size);
        LambdaQueryWrapper<UserPointsRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(UserPointsRecord::getCreateTime);
        Page<UserPointsRecord> resultPage = userPointsRecordMapper.selectPage(pager, wrapper);
        return Result.success(resultPage.getRecords());
    }
}