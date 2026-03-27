package com.xingtuai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xingtuai.XingtuaiApplication;
import com.xingtuai.dto.LoginDto;
import com.xingtuai.entity.User;
import com.xingtuai.mapper.UserMapper;
import com.xingtuai.service.impl.UserServiceImpl;
import com.xingtuai.vo.LoginVo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ContextConfiguration;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ContextConfiguration(classes = XingtuaiApplication.class)
class UserServiceTest {

    @Autowired
    private UserServiceImpl userService;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Test
    void testRegisterAndLogin() {
        // 清理可能存在的测试数据
        LambdaQueryWrapper<User> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(User::getUsername, "testuser");
        userMapper.delete(deleteWrapper);
        
        // 测试注册
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("testpass");
        user.setEmail("test@example.com");
        user.setRole(0);
        user.setVersion(0);
        
        boolean registerSuccess = userService.register(user);
        assertTrue(registerSuccess, "注册应该成功");
        
        // 测试登录
        LoginDto loginDto = new LoginDto();
        loginDto.setUsername("testuser");
        loginDto.setPassword("testpass");
        
        LoginVo loginVo = userService.login(loginDto);
        assertNotNull(loginVo, "登录应该成功");
        assertEquals("testuser", loginVo.getUsername());
        assertNotNull(loginVo.getToken());
        
        // 清理测试数据
        LambdaQueryWrapper<User> cleanupWrapper = new LambdaQueryWrapper<>();
        cleanupWrapper.eq(User::getUsername, "testuser");
        userMapper.delete(cleanupWrapper);
    }
}