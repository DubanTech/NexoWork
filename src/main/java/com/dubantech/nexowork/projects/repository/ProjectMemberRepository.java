package com.dubantech.nexowork.projects.repository;

import com.dubantech.nexowork.projects.entity.ProjectMember;
import com.dubantech.nexowork.projects.enumtype.MembershipStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectMemberRepository
        extends JpaRepository<ProjectMember, Long> {

    Optional<ProjectMember> findByProject_IdAndUser_Id(
            Long projectId,
            Long userId
    );

    boolean existsByProject_IdAndUser_IdAndMembershipStatus(
            Long projectId,
            Long userId,
            MembershipStatus status
    );

    List<ProjectMember> findAllByProject_IdAndMembershipStatus(
            Long projectId,
            MembershipStatus status
    );

    Page<ProjectMember> findAllByUser_IdAndMembershipStatus(
            Long userId,
            MembershipStatus status,
            Pageable pageable
    );

}
