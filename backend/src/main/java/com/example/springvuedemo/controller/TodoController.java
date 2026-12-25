package com.example.springvuedemo.controller;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final List<Todo> todos = new CopyOnWriteArrayList<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public TodoController() {
        addSeed("Spring Boot API 만들기", true);
        addSeed("Vue 3 화면 붙이기", false);
        addSeed("로컬 8080 포트에서 실행 확인하기", false);
    }

    @GetMapping
    public List<Todo> list() {
        return List.copyOf(todos);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Todo create(@RequestBody CreateTodoRequest request) {
        String title = normalizeTitle(request == null ? null : request.title());
        return addSeed(title, false);
    }

    @PatchMapping("/{id}")
    public Todo update(@PathVariable long id, @RequestBody UpdateTodoRequest request) {
        if (request == null || request.completed() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "completed 값이 필요합니다.");
        }

        Todo current = find(id);
        Todo updated = new Todo(current.id(), current.title(), request.completed());
        int index = todos.indexOf(current);
        todos.set(index, updated);
        return updated;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        Todo current = find(id);
        todos.remove(current);
    }

    private Todo addSeed(String title, boolean completed) {
        Todo todo = new Todo(sequence.incrementAndGet(), title, completed);
        todos.add(todo);
        return todo;
    }

    private Todo find(long id) {
        return todos.stream()
                .filter(todo -> todo.id() == id)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "할 일을 찾을 수 없습니다. id=" + id));
    }

    private String normalizeTitle(String rawTitle) {
        String title = rawTitle == null ? "" : rawTitle.trim();
        if (title.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "할 일 내용을 입력해 주세요.");
        }
        if (title.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "할 일은 100자 이내로 입력해 주세요.");
        }
        return title;
    }

    public record Todo(long id, String title, boolean completed) {
    }

    public record CreateTodoRequest(String title) {
    }

    public record UpdateTodoRequest(Boolean completed) {
    }
}
