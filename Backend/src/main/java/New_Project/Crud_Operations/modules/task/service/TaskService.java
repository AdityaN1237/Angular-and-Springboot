package New_Project.Crud_Operations.modules.task.service;

import New_Project.Crud_Operations.modules.task.model.Task;
import New_Project.Crud_Operations.modules.task.repository.TaskRepository;
import New_Project.Crud_Operations.modules.user.model.User;
import New_Project.Crud_Operations.modules.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public Task createTask(Task task, User assigner) {
        // ADMIN can assign to MANAGER or TEAM_MEMBER
        if (assigner.getRole() == User.Role.MANAGER) {
            User assignee = userRepository.findById(task.getAssignedTo())
                    .orElseThrow(() -> new RuntimeException("Assignee not found"));

            // MANAGER can assign only to TEAM_MEMBER under them
            Long assigneeManagerId = assignee.getReportingManager() != null ? assignee.getReportingManager().getId() : null;

            if (assignee.getRole() != User.Role.TEAM_MEMBER || !assigner.getId().equals(assigneeManagerId)) {
                throw new RuntimeException("MANAGER can assign only to TEAM_MEMBER under them");
            }
        }
        task.setAssignedBy(assigner.getId());
        return taskRepository.save(task);
    }

    public List<Task> getTasks(User requester) {
        if (requester.getRole() == User.Role.ADMIN) {
            return taskRepository.findAll();
        } else if (requester.getRole() == User.Role.MANAGER) {
            // get all TEAM_MEMBER under this MANAGER
            List<Long> teamMemberIds = userRepository.findAll().stream()
                    .filter(u -> u.getRole() == User.Role.TEAM_MEMBER)
                    .filter(u -> u.getReportingManager() != null && u.getReportingManager().getId().equals(requester.getId()))
                    .map(User::getId)
                    .collect(Collectors.toList());

            return taskRepository.findAll().stream()
                    .filter(t -> teamMemberIds.contains(t.getAssignedTo()))
                    .collect(Collectors.toList());
        } else {
            return taskRepository.findByAssignedTo(requester.getId());
        }
    }

    public void deleteTask(Long taskId, User requester) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        if (requester.getRole() == User.Role.ADMIN ||
           (requester.getRole() == User.Role.MANAGER && task.getAssignedBy().equals(requester.getId()))) {
            taskRepository.deleteById(taskId);
        } else {
            throw new RuntimeException("Unauthorized to delete this task");
        }
    }

    public Task updateTask(Task updatedTask, Long taskId, User requester) {
    Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("Task not found"));

    if (requester.getRole() == User.Role.ADMIN) {
        // Admin can update any task
    } else if (requester.getRole() == User.Role.MANAGER) {
        User assignee = userRepository.findById(task.getAssignedTo())
                .orElseThrow(() -> new RuntimeException("Assignee not found"));

        Long assigneeManagerId = assignee.getReportingManager() != null ? assignee.getReportingManager().getId() : null;

        if (!requester.getId().equals(assigneeManagerId)) {
            throw new RuntimeException("MANAGER can only update tasks for TEAM_MEMBER under them");
        }
    } else {
        throw new RuntimeException("Unauthorized to update this task");
    }

    task.setTitle(updatedTask.getTitle());
    task.setDescription(updatedTask.getDescription());
    task.setPriority(updatedTask.getPriority());
    task.setDueDate(updatedTask.getDueDate());
    task.setAssignedTo(updatedTask.getAssignedTo());
    return taskRepository.save(task);
}


    public void deleteAllTasks(User requester) {
        if (requester.getRole() == User.Role.ADMIN) {
            taskRepository.deleteAll();
        } else {
            throw new RuntimeException("Only ADMIN can delete all tasks");
        }
    }
}
