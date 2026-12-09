package com.dubantech.nexowork.projects;

import com.dubantech.nexowork.projects.entity.Project;
import com.dubantech.nexowork.projects.entity.ProjectMember;
import com.dubantech.nexowork.projects.enumtype.MembershipStatus;
import com.dubantech.nexowork.users.entity.User;
import com.dubantech.nexowork.users.entity.UserRole;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ProjectMemberTest {

    @Test
    void shouldCreateActiveMembership() {

        User manager = new User(
                "Carlos",
                "Gomez",
                "carlos@test.com",
                "test-hash",
                UserRole.PROJECT_MANAGER
        );

        User member = new User(
                "Maria",
                "Lopez",
                "maria@test.com",
                "test-hash",
                UserRole.MEMBER
        );

        Project project = new Project(
                "NexoWork",
                "Proyecto de prueba",
                manager,
                LocalDate.now(),
                null
        );

        ProjectMember membership =
                new ProjectMember(project, member);

        assertEquals(
                MembershipStatus.ACTIVE,
                membership.getMembershipStatus()
        );

        assertTrue(membership.isActive());
    }

    @Test
    void shouldRemoveMembership() {

        User manager = new User(
                "Carlos",
                "Gomez",
                "carlos@test.com",
                "test-hash",
                UserRole.PROJECT_MANAGER
        );

        User member = new User(
                "Maria",
                "Lopez",
                "maria@test.com",
                "test-hash",
                UserRole.MEMBER
        );

        Project project = new Project(
                "NexoWork",
                "Proyecto de prueba",
                manager,
                LocalDate.now(),
                null
        );

        ProjectMember membership =
                new ProjectMember(project, member);

        membership.remove();

        assertEquals(
                MembershipStatus.REMOVED,
                membership.getMembershipStatus()
        );

        assertNotNull(membership.getRemovedAt());
    }

    @Test
    void shouldReactivateMembership() {

        User manager = new User(
                "Carlos",
                "Gomez",
                "carlos@test.com",
                "test-hash",
                UserRole.PROJECT_MANAGER
        );

        User member = new User(
                "Maria",
                "Lopez",
                "maria@test.com",
                "test-hash",
                UserRole.MEMBER
        );

        Project project = new Project(
                "NexoWork",
                "Proyecto de prueba",
                manager,
                LocalDate.now(),
                null
        );

        ProjectMember membership =
                new ProjectMember(project, member);

        membership.remove();
        membership.reactivate();

        assertTrue(membership.isActive());
        assertNull(membership.getRemovedAt());
    }

    @Test
    void shouldRejectInactiveUser() {

        User manager = new User(
                "Carlos",
                "Gomez",
                "carlos@test.com",
                "test-hash",
                UserRole.PROJECT_MANAGER
        );

        User member = new User(
                "Maria",
                "Lopez",
                "maria@test.com",
                "test-hash",
                UserRole.MEMBER
        );

        member.deactivate();

        Project project = new Project(
                "NexoWork",
                "Proyecto de prueba",
                manager,
                LocalDate.now(),
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new ProjectMember(project, member)
        );
    }
}
