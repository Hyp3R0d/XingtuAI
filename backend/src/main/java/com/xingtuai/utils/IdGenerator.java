package com.xingtuai.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

public class IdGenerator {
    
    private static final AtomicLong counter = new AtomicLong(System.currentTimeMillis() % 1000000);
    
    public static String generateTaskId() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        long seq = counter.incrementAndGet() % 1000000;
        return "TASK_" + timestamp + String.format("%06d", seq);
    }
}