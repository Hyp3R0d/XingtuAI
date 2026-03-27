package com.xingtuai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xingtuai.entity.User;
import com.xingtuai.entity.UserPointsRecord;
import com.xingtuai.mapper.UserMapper;
import com.xingtuai.mapper.UserPointsRecordMapper;
import com.xingtuai.service.UserService;
import com.xingtuai.dto.LoginDto;
import com.xingtuai.vo.LoginVo;
import com.xingtuai.common.enums.PointsRecordTypeEnum;
import com.xingtuai.config.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private UserPointsRecordMapper userPointsRecordMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public LoginVo login(LoginDto loginDto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, loginDto.getUsername());
        User user = userMapper.selectOne(wrapper);
        
        if (user != null && passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
            LoginVo vo = new LoginVo();
            vo.setToken(jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole()));
            vo.setUsername(user.getUsername());
            vo.setUserId(user.getId());
            vo.setRole(user.getRole() == 1 ? "admin" : "user");
            return vo;
        }
        
        return null;
    }
    
    @Override
    @Transactional
    public boolean register(User user) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, user.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            return false;
        }
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setPoints(100); // 新用户赠送100积分
        user.setRole(0); // 普通用户
        user.setVersion(0); // 初始版本号
        
        return userMapper.insert(user) > 0;
    }
    
    @Override
    @Transactional
    public boolean updateUserPoints(Long userId, Integer points, boolean isAdd) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }
        
        if (isAdd) {
            // 增加积分
            int result = userMapper.refundPoints(userId, points, user.getVersion());
            if (result == 0) {
                return false; // 乐观锁失败
            }
        } else {
            // 扣除积分
            if (user.getPoints() < points) {
                return false; // 积分不足
            }
            
            int result = userMapper.deductPoints(userId, points, user.getVersion());
            if (result == 0) {
                return false; // 乐观锁失败
            }
        }
        
        // 记录积分变动
        UserPointsRecord record = new UserPointsRecord();
        record.setUserId(userId);
        record.setPointsChange(isAdd ? points : -points);
        record.setType(isAdd ? PointsRecordTypeEnum.RECHARGE.getCode() : PointsRecordTypeEnum.CONSUME.getCode());
        record.setReason(isAdd ? "充值" : "AI任务消费");
        userPointsRecordMapper.insert(record);
        
        return true;
    }
    
    @Override
    public User findByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return userMapper.selectOne(wrapper);
    }
}