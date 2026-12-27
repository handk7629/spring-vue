package com.example.springvuedemo.controller;

import java.util.List;

import org.springframework.data.domain.Sort;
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

import com.example.springvuedemo.todo.TodoEntity;
import com.example.springvuedemo.todo.TodoRepository;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoRepository repository;

    public TodoController(TodoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Todo> list() {
        return repository.findAll(Sort.by("id")).stream()
                .map(Todo::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Todo create(@RequestBody CreateTodoRequest request) {
        String title = normalizeTitle(request == null ? null : request.title());
        return Todo.from(repository.save(new TodoEntity(title, false)));
    }

    @PatchMapping("/{id}")
    public Todo update(@PathVariable long id, @RequestBody UpdateTodoRequest request) {
        if (request == null || request.completed() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "completed 값이 필요합니다.");
        }

        TodoEntity todo = find(id);
        todo.setCompleted(request.completed());
        return Todo.from(repository.save(todo));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        TodoEntity todo = find(id);
        repository.delete(todo);
    }

    private TodoEntity find(long id) {
        return repository.findById(id)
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
        static Todo from(TodoEntity entity) {
            return new Todo(entity.getId(), entity.getTitle(), entity.isCompleted());
        }
    }

    public record CreateTodoRequest(String title) {
    }

    public record UpdateTodoRequest(Boolean completed) {
    }
}
