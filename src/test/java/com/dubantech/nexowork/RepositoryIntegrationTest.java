
package com.dubantech.nexowork;

import com.dubantech.nexowork.projects.entity.Project;
import com.dubantech.nexowork.projects.entity.ProjectMember;
import com.dubantech.nexowork.projects.repository.ProjectMemberRepository;
import com.dubantech.nexowork.projects.repository.ProjectRepository;
import com.dubantech.nexowork.tasks.entity.Task;
import com.dubantech.nexowork.tasks.enumtype.TaskPriority;
import com.dubantech.nexowork.tasks.repository.TaskRepository;
import com.dubantech.nexowork.users.entity.User;
import com.dubantech.nexowork.users.entity.UserRole;
import com.dubantech.nexowork.users.repository.UserRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class RepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectMemberRepository projectMemberRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void shouldPersistProjectMembersAndAssignedTasks() {

        // 1. Crear usuarios

        String suffix = UUID.randomUUID().toString();

        User manager = new User(
                "Carlos",
                "Gomez",
                "carlos-" + suffix + "@test.com",
                "test-hash",
                UserRole.PROJECT_MANAGER
        );

        User member = new User(
                "Maria",
                "Lopez",
                "maria-" + suffix + "@test.com",
                "test-hash",
                UserRole.MEMBER
        );

        manager = userRepository.saveAndFlush(manager);
        member = userRepository.saveAndFlush(member);

        assertNotNull(manager.getId());
        assertNotNull(member.getId());

        // 2. Crear proyecto

        Project project = new Project(
                "NexoWork Integration Test",
                "Proyecto de prueba de integración",
                manager,
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        project = projectRepository.saveAndFlush(project);

        assertNotNull(project.getId());

        // 3. Registrar gerente como participante

        ProjectMember managerMembership =
                new ProjectMember(project, manager);

        managerMembership =
                projectMemberRepository.saveAndFlush(managerMembership);

        // 4. Registrar colaborador

        ProjectMember memberMembership =
                new ProjectMember(project, member);

        memberMembership =
                projectMemberRepository.saveAndFlush(memberMembership);

        assertNotNull(managerMembership.getId());
        assertNotNull(memberMembership.getId());

        // 5. Crear tarea

        Task task = new Task(
                "Implementar autenticación",
                "Crear el módulo de autenticación",
                project,
                manager,
                TaskPriority.HIGH,
                LocalDate.now().plusDays(10)
        );

        // 6. Asignar tarea al colaborador

        task.assignTo(memberMembership);

        // 7. Guardar tarea

        Task savedTask = taskRepository.saveAndFlush(task);

        assertNotNull(savedTask.getId());

        // 8. Consultar tareas del colaborador

        Page<Task> assignedTasks =
                taskRepository.findAllByAssigneeMembership_User_Id(
                        member.getId(),
                        PageRequest.of(0, 20)
                );

        assertTrue(
                assignedTasks.getContent().stream()
                        .anyMatch(
                                found -> found.getId().equals(savedTask.getId())
                        )
        );

        // 9. Comprobar la relación del proyecto

        assertEquals(
                manager.getId(),
                savedTask.getProject().getManager().getId()
        );

        // 10. Comprobar el responsable

        assertEquals(
                member.getId(),
                savedTask.getAssigneeMembership().getUser().getId()
        );
    }
}
