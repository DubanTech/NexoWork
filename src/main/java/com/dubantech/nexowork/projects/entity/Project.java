
package com.dubantech.nexowork.projects.entity;

import com.dubantech.nexowork.projects.enumtype.ProjectStatus;
import com.dubantech.nexowork.users.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ProjectStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "manager_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_projects_manager")
    )
    private User manager;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // Constructor requerido por JPA
    protected Project() {
    }

    // Constructor para crear proyectos
    public Project(
            String name,
            String description,
            User manager,
            LocalDate startDate,
            LocalDate endDate
    ) {
        this.name = validateName(name);
        this.description = description;
        this.manager = Objects.requireNonNull(manager);
        this.status = ProjectStatus.PLANNED;
        this.startDate = Objects.requireNonNull(startDate);
        this.endDate = endDate;

        validateDates();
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

    public void updateDetails(
            String name,
            String description,
            LocalDate startDate,
            LocalDate endDate
    ) {
        this.name = validateName(name);
        this.description = description;
        this.startDate = Objects.requireNonNull(startDate);
        this.endDate = endDate;

        validateDates();
    }

    public void changeStatus(ProjectStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    public void changeManager(User manager) {
        this.manager = Objects.requireNonNull(manager);
    }

    private String validateName(String name) {
        Objects.requireNonNull(name, "El nombre es obligatorio");

        String normalized = name.trim();

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre del proyecto no puede estar vacío"
            );
        }

        if (normalized.length() > 150) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 150 caracteres"
            );
        }

        return normalized;
    }

    private void validateDates() {
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "La fecha de finalización no puede ser anterior a la fecha de inicio"
            );
        }
    }

    // Getters

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public User getManager() {
        return manager;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
