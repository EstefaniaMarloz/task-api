package com.estefania.taskapi.repository;

import com.estefania.taskapi.entity.Task;
import com.estefania.taskapi.entity.User;
import com.estefania.taskapi.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUserOrderByCreatedAtDesc(User user);

    List<Task> findByUserAndStatus(User user, TaskStatus status);

    Optional<Task> findByIdAndUser(Long id, User user);

    List<Task> findAllByOrderByCreatedAtDesc();
}
