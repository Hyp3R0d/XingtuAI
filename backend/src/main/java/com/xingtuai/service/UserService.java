package com.xingtuai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xingtuai.entity.User;
import com.xingtuai.dto.LoginDto;
import com.xingtuai.vo.LoginVo;

public interface UserService extends IService<User> {
    LoginVo login(LoginDto loginDto);
    boolean register(User user);
    boolean updateUserPoints(Long userId, Integer points, boolean isAdd);
    User findByUsername(String username);
}