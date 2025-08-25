package New_Project.Crud_Operations.modules.task.controller;

import New_Project.Crud_Operations.modules.task.model.Task;
import New_Project.Crud_Operations.modules.task.service.TaskService;
import New_Project.Crud_Operations.modules.user.model.User;
import New_Project.Crud_Operations.modules.user.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final UserRepository userRepository;

    public TaskController(TaskService taskService, UserRepository userRepository) {
        this.taskService = taskService;
        this.userRepository = userRepository;
    }

    // DTO for assignable users
    public static class AssignableUserDTO {
        private Long id;
        private String fullName;

        public AssignableUserDTO(Long id, String fullName) {
            this.id = id;
            this.fullName = fullName;
        }

        public Long getId() { return id; }
        public String getFullName() { return fullName; }
    }

    // ✅ Create a Task
    @PostMapping("/{userId}/{role}")
    public Task createTask(@RequestBody Task task,
                           @PathVariable Long userId,
                           @PathVariable String role) {
        User assigner = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!assigner.getRole().name().equalsIgnoreCase(role)) {
            throw new RuntimeException("Role mismatch for user");
        }
        return taskService.createTask(task, assigner);
    }

    // ✅ Get tasks by userId and role
    @GetMapping("/{userId}/{role}")
    public List<Task> getTasks(@PathVariable Long userId,
                               @PathVariable String role) {
        User requester = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!requester.getRole().name().equalsIgnoreCase(role)) {
            throw new RuntimeException("Role mismatch for user");
        }
        return taskService.getTasks(requester);
    }

    // ✅ Delete task by taskId, userId, and role
    // ✅ Delete task by taskId, userId, and role
@DeleteMapping("/{taskId}/{userId}/{role}")
public ResponseEntity<Map<String, String>> deleteTask(@PathVariable Long taskId,
                                                      @PathVariable Long userId,
                                                      @PathVariable String role) {
    User requester = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

    if (!requester.getRole().name().equalsIgnoreCase(role)) {
        throw new RuntimeException("Role mismatch for user");
    }

    taskService.deleteTask(taskId, requester);

    // Return JSON message
    return ResponseEntity.ok(Map.of("message", "Task with ID " + taskId + " deleted successfully"));
}

    // ✅ Update task by taskId, userId, and role
    @PutMapping("/{taskId}/{userId}/{role}")
    public Task updateTask(@PathVariable Long taskId,
                           @PathVariable Long userId,
                           @PathVariable String role,
                           @RequestBody Task task) {
        User requester = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!requester.getRole().name().equalsIgnoreCase(role)) {
            throw new RuntimeException("Role mismatch for user");
        }
        return taskService.updateTask(task, taskId, requester);
    }

    // ✅ Delete all tasks (ADMIN only)
@DeleteMapping("/all/{userId}/{role}")
public ResponseEntity<Map<String, String>> deleteAllTasks(@PathVariable Long userId,
                                                          @PathVariable String role) {
    User requester = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

    if (!requester.getRole().name().equalsIgnoreCase(role)) {
        throw new RuntimeException("Role mismatch for user");
    }

    taskService.deleteAllTasks(requester);

    // Return JSON message
    return ResponseEntity.ok(Map.of("message", "All tasks deleted successfully"));
}

    // ✅ Get list of assignable users based on role and reporting manager
    @GetMapping("/assignable/{userId}/{role}")
    public List<AssignableUserDTO> getAssignableUsers(@PathVariable Long userId,
                                                      @PathVariable String role) {
        User assigner = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!assigner.getRole().name().equalsIgnoreCase(role)) {
            throw new RuntimeException("Role mismatch for user");
        }

        List<User> users;

        if (assigner.getRole() == User.Role.ADMIN) {
            // ADMIN can assign tasks to MANAGER and TEAM_MEMBER
            users = userRepository.findAll().stream()
                    .filter(u -> u.getRole() == User.Role.MANAGER || u.getRole() == User.Role.TEAM_MEMBER)
                    .toList();
        } else if (assigner.getRole() == User.Role.MANAGER) {
            // MANAGER can assign tasks only to TEAM_MEMBER under them
            users = userRepository.findAll().stream()
                    .filter(u -> u.getRole() == User.Role.TEAM_MEMBER)
                    .filter(u -> u.getReportingManager() != null
                            && u.getReportingManager().getId().equals(assigner.getId()))
                    .toList();
        } else {
            // TEAM_MEMBER cannot assign tasks
            users = List.of();
        }

        // Map to DTO with full name
        return users.stream()
                .map(u -> new AssignableUserDTO(u.getId(), u.getFirstName() + " " + u.getLastName()))
                .toList();
    }
}
