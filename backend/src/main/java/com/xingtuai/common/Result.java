package com.xingtuai.common;

import lombok.Data;

@Data
public class Result {
    private int code;
    private String message;
    private Object data;
    
    public Result(int code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }
    
    public static Result success(Object data) {
        return new Result(200, "success", data);
    }
    
    public static Result success(String message) {
        return new Result(200, message, null);
    }
    
    public static Result error(String message) {
        return new Result(400, message, null);
    }
    
    public static Result error(int code, String message) {
        return new Result(code, message, null);
    }
}