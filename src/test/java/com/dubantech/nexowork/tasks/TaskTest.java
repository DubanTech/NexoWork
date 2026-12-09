
package com.dubantech.nexowork.tasks;

import com.dubantech.nexowork.projects.entity.Project;
import com.dubantech.nexowork.projects.entity.ProjectMember;
import com.dubantech.nexowork.tasks.entity.Task;
import com.dubantech.nexowork.tasks.enumtype.TaskPriority;
import com.dubantech.nexowork.tasks.enumtype.TaskStatus;
import com.dubantech.nexowork.users.entity.User;
import com.dubantech.nexowork.users.entity.UserRole;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    private User createManager() {
        return new User(
                "Carlos",
                "Gomez",
                "carlos@test.com",
                "test-hash",
                UserRole.PROJECT_MANAGER
        );
    }

    private User createMember(String email) {
        return new User(
                "Maria",
                "Lopez",
                email,
                "test-hash",
                UserRole.MEMBER
        );
    }

    private Project createProject(User manager, String name) {
        return new Project(
                name,
                "Proyecto de prueba",
                manager,
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );
    }

    @Test
    void shouldCreateTaskWithDefaultStatus() {

        User manager = createManager();
        Project project = createProject(manager, "NexoWork");

        Task task = new Task(
                "Implementar autenticacion",
                "Crear módulo de autenticación",
                project,
                manager,
                TaskPriority.HIGH,
                LocalDate.now().plusDays(10)
        );

        assertEquals(TaskStatus.TODO, task.getStatus());
        assertEquals(TaskPriority.HIGH, task.getPriority());
    }

    @Test
    void shouldAssignActiveMemberFromSameProject() {

        User manager = createManager();
        User member = createMember("maria@test.com");

        Project project = createProject(manager, "NexoWork");

        ProjectMember membership =
                new ProjectMember(project, member);

        Task task = new Task(
                "Implementar login",
                "Crear endpoint de inicio de sesión",
                project,
                manager,
                TaskPriority.HIGH,
                LocalDate.now().plusDays(5)
        );

        task.assignTo(membership);

        assertSame(
                membership,
                task.getAssigneeMembership()
        );
    }

    @Test
    void shouldRejectRemovedMember() {

        User manager = createManager();
        User member = createMember("maria@test.com");

        Project project = createProject(manager, "NexoWork");

        ProjectMember membership =
                new ProjectMember(project, member);

        membership.remove();

        Task task = new Task(
                "Crear endpoint",
                "Implementar API",
                project,
                manager,
                TaskPriority.MEDIUM,
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> task.assignTo(membership)
        );
    }

    @Test
    void shouldRejectMemberFromAnotherProject() {

        User manager = createManager();
        User member = createMember("maria@test.com");

        Project projectA = createProject(manager, "Proyecto A");
        Project projectB = createProject(manager, "Proyecto B");

        ProjectMember membership =
                new ProjectMember(projectB, member);

        Task task = new Task(
                "Crear endpoint",
                "Implementar API",
                projectA,
                manager,
                TaskPriority.MEDIUM,
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> task.assignTo(membership)
        );
    }

    @Test
    void shouldUnassignTask() {

        User manager = createManager();
        User member = createMember("maria@test.com");

        Project project = createProject(manager, "NexoWork");

        ProjectMember membership =
                new ProjectMember(project, member);

        Task task = new Task(
                "Crear endpoint",
                "Implementar API",
                project,
                manager,
                TaskPriority.MEDIUM,
                null
        );

        task.assignTo(membership);
        task.unassign();

        assertNull(task.getAssigneeMembership());
    }
}
