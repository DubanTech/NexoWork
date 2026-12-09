package com.dubantech.nexowork.projects.repository;

import com.dubantech.nexowork.projects.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository
        extends JpaRepository<Project, Long> {

    Page<Project> findAllByManager_Id(
            Long managerId,
            Pageable pageable
    );

}
