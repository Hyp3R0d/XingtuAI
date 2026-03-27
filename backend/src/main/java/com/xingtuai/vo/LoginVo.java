package com.xingtuai.vo;

import lombok.Data;

@Data
public class LoginVo {
    private String token;
    private String username;
    private String role;
    private Long userId;
}