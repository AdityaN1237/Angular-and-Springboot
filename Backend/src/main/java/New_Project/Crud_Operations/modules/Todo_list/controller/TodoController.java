package New_Project.Crud_Operations.modules.Todo_list.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import New_Project.Crud_Operations.modules.Todo_list.model.Todo;
import New_Project.Crud_Operations.modules.Todo_list.repository.TodoRepository;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    @Autowired
    private TodoRepository repository;

    // Create Todo
    @PostMapping
    public ResponseEntity<Todo> create(@RequestBody Todo todo) {
        return ResponseEntity.ok(repository.save(todo));
    }

    // Get All Todos
    @GetMapping
    public ResponseEntity<List<Todo>> getAll() {
        return ResponseEntity.ok(repository.findAll());
    }

    // Update Todo
    @PutMapping("/{id}")
    public ResponseEntity<Todo> update(@PathVariable Long id, @RequestBody Todo todo) {
        Optional<Todo> todoData = repository.findById(id);

        if (todoData.isPresent()) {
            Todo _todo = todoData.get();
            _todo.setTitle(todo.getTitle());
            _todo.setDescription(todo.getDescription());
            _todo.setPriority(todo.getPriority());
            _todo.setCategory(todo.getCategory());
            _todo.setStatus(todo.getStatus());
            _todo.setDueDate(todo.getDueDate());
            return ResponseEntity.ok(repository.save(_todo));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Toggle Status
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Todo> toggleStatus(@PathVariable Long id) {
        Optional<Todo> todoData = repository.findById(id);

        if (todoData.isPresent()) {
            Todo todo = todoData.get();
            todo.setStatus(todo.getStatus().equalsIgnoreCase("Completed") ? "Pending" : "Completed");
            return ResponseEntity.ok(repository.save(todo));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete Todo by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Delete All Todos
    @DeleteMapping
    public ResponseEntity<Void> deleteAll() {
        repository.deleteAll();
        return ResponseEntity.noContent().build();
    }
}
