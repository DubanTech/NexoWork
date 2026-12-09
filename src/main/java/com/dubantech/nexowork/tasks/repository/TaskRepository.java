package com.dubantech.nexowork.tasks.repository;

import com.dubantech.nexowork.tasks.entity.Task;
import com.dubantech.nexowork.tasks.enumtype.TaskStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findAllByProject_Id(
            Long projectId,
            Pageable pageable
    );

    Page<Task> findAllByAssigneeMembership_User_Id(
            Long userId,
            Pageable pageable
    );

    Page<Task> findAllByAssigneeMembership_User_IdAndStatus(
            Long userId,
            TaskStatus status,
            Pageable pageable
    );

    Page<Task> findAllByProject_IdAndStatus(
            Long projectId,
            TaskStatus status,
            Pageable pageable
    );

}