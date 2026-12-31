package com.hssame19.taskly.persistence;

import com.hssame19.taskly.domain.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<TaskEntity, String> {
    Page<TaskEntity> findByStatusOrderByCreatedAtDesc(TaskStatus status, Pageable pageable);

    Page<TaskEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
