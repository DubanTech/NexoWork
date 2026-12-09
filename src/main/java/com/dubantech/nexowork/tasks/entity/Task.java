
package com.dubantech.nexowork.tasks.entity;

import com.dubantech.nexowork.projects.entity.Project;
import com.dubantech.nexowork.projects.entity.ProjectMember;
import com.dubantech.nexowork.projects.enumtype.MembershipStatus;
import com.dubantech.nexowork.tasks.enumtype.TaskPriority;
import com.dubantech.nexowork.tasks.enumtype.TaskStatus;
import com.dubantech.nexowork.users.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "assignee_id")
private Long assigneeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TaskStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private TaskPriority priority;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "project_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_tasks_project")
    )
    private Project project;

    /*
     * La participación del responsable se identifica mediante
     * project_id + assignee_id.
     *
     * project_id ya está mapeado en la asociación "project",
     * por eso aquí se marca como de solo lectura.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(
            name = "project_id",
            referencedColumnName = "project_id",
            insertable = false,
            updatable = false
        ),
        @JoinColumn(
            name = "assignee_id",
            referencedColumnName = "user_id",
            insertable = false,
            updatable = false
        )
    })
    private ProjectMember assigneeMembership;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "created_by_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_tasks_created_by")
    )
    private User createdBy;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Task() {
    }

    public Task(
            String title,
            String description,
            Project project,
            User createdBy,
            TaskPriority priority,
            LocalDate dueDate
    ) {

        this.title = validateTitle(title);
        this.description = description;
        this.project = Objects.requireNonNull(project);
        this.createdBy = Objects.requireNonNull(createdBy);
        this.priority = Objects.requireNonNull(priority);
        this.status = TaskStatus.TODO;
        this.dueDate = dueDate;

        if (!createdBy.isActive()) {
            throw new IllegalArgumentException(
                "El creador debe ser un usuario activo"
            );
        }

        validateDueDate();
    }

    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void assignTo(ProjectMember membership) {

        Objects.requireNonNull(
            membership,
            "La participación es obligatoria"
        );

        if (membership.getMembershipStatus() != MembershipStatus.ACTIVE) {
            throw new IllegalArgumentException(
                "El colaborador no participa activamente en el proyecto"
            );
        }

        if (!membership.getUser().isActive()) {
            throw new IllegalArgumentException(
                "No se puede asignar una tarea a un usuario inactivo"
            );
        }

        if (!belongsToSameProject(membership)) {
            throw new IllegalArgumentException(
                "El colaborador no pertenece al proyecto de la tarea"
            );
        }

        this.assigneeMembership = membership;
        this.assigneeId = membership.getUser().getId();
    }

    public void unassign() {
        this.assigneeMembership = null;
        this.assigneeId = null;
    }

    public void changeStatus(TaskStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    public void changePriority(TaskPriority priority) {
        this.priority = Objects.requireNonNull(priority);
    }

    public void updateDetails(
            String title,
            String description,
            LocalDate dueDate
    ) {

        this.title = validateTitle(title);
        this.description = description;
        this.dueDate = dueDate;

        validateDueDate();
    }

    private boolean belongsToSameProject(ProjectMember membership) {

        Project membershipProject = membership.getProject();

        if (this.project == membershipProject) {
            return true;
        }

        return this.project.getId() != null
            && this.project.getId().equals(membershipProject.getId());
    }

    private String validateTitle(String title) {

        Objects.requireNonNull(title, "El título es obligatorio");

        String normalized = title.trim();

        if (normalized.isEmpty() || normalized.length() > 200) {
            throw new IllegalArgumentException(
                "El título debe tener entre 1 y 200 caracteres"
            );
        }

        return normalized;
    }

    private void validateDueDate() {

        if (dueDate != null
                && project.getEndDate() != null
                && dueDate.isAfter(project.getEndDate())) {

            throw new IllegalArgumentException(
                "La fecha de vencimiento supera la fecha de finalización del proyecto"
            );
        }
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public Project getProject() {
        return project;
    }

    public ProjectMember getAssigneeMembership() {
        return assigneeMembership;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }
}
