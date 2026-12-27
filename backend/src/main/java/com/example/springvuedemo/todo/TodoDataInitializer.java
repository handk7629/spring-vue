package com.example.springvuedemo.todo;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class TodoDataInitializer implements ApplicationRunner {

    private final TodoRepository repository;

    public TodoDataInitializer(TodoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                new TodoEntity("Spring Boot API 만들기", true),
                new TodoEntity("Vue 3 화면 붙이기", false),
                new TodoEntity("PostgreSQL에 할 일 저장하기", false)));
    }
}
