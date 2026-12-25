package com.example.springvuedemo.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HelloController {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @GetMapping("/hello")
    public HelloResponse hello() {
        return new HelloResponse(
                "안녕하세요! Spring Boot가 응답했습니다.",
                "Vue 3",
                LocalDateTime.now().format(FORMATTER));
    }

    public record HelloResponse(String message, String frontend, String serverTime) {
    }
}
