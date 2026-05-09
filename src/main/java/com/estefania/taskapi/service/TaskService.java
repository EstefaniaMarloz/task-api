package com.estefania.taskapi.service;

import com.estefania.taskapi.dto.request.TaskRequest;
import com.estefania.taskapi.dto.response.TaskResponse;
import com.estefania.taskapi.entity.Task;
import com.estefania.taskapi.entity.User;
import com.estefania.taskapi.enums.Role;
import com.estefania.taskapi.enums.TaskPriority;
import com.estefania.taskapi.enums.TaskStatus;
import com.estefania.taskapi.exception.ResourceNotFoundException;
import com.estefania.taskapi.exception.TaskNotOwnedException;
import com.estefania.taskapi.repository.TaskRepository;
import com.estefania.taskapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public List<TaskResponse> getAllTasks(String username) {
        User user = findUser(username);
        List<Task> tasks = user.getRole() == Role.ADMIN
                ? taskRepository.findAllByOrderByCreatedAtDesc()
                : taskRepository.findByUserOrderByCreatedAtDesc(user);
        return tasks.stream().map(this::toResponse).toList();
    }

    public TaskResponse getTaskById(Long id, String username) {
        User user = findUser(username);
        Task task = findTask(id);
        assertOwnership(task, user);
        return toResponse(task);
    }

    @Transactional
    public TaskResponse createTask(TaskRequest request, String username) {
        User user = findUser(username);
        Task task = Task.builder()
                .title(request.title())
                .description(request.description())
                .status(request.status() != null ? request.status() : TaskStatus.PENDING)
                .priority(request.priority() != null ? request.priority() : TaskPriority.MEDIUM)
                .dueDate(request.dueDate())
                .user(user)
                .build();
        return toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTask(Long id, TaskRequest request, String username) {
        User user = findUser(username);
        Task task = findTask(id);
        assertOwnership(task, user);

        task.setTitle(request.title());
        task.setDescription(request.description());
        if (request.status() != null) task.setStatus(request.status());
        if (request.priority() != null) task.setPriority(request.priority());
        task.setDueDate(request.dueDate());

        return toResponse(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id, String username) {
        User user = findUser(username);
        Task task = findTask(id);
        assertOwnership(task, user);
        taskRepository.delete(task);
    }

    private void assertOwnership(Task task, User user) {
        if (user.getRole() != Role.ADMIN && !task.getUser().getId().equals(user.getId())) {
            throw new TaskNotOwnedException("You do not have permission to access task with id: " + task.getId());
        }
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    private TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getUser().getUsername(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
