
package com.dubantech.nexowork.projects.entity;

import com.dubantech.nexowork.projects.enumtype.MembershipStatus;
import com.dubantech.nexowork.users.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(
    name = "project_members",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_project_members_project_user",
            columnNames = {"project_id", "user_id"}
        )
    }
)
public class ProjectMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "project_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_project_members_project")
    )
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "user_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_project_members_user")
    )
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "membership_status", nullable = false, length = 20)
    private MembershipStatus membershipStatus;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    @Column(name = "removed_at")
    private Instant removedAt;

    protected ProjectMember() {
    }

    public ProjectMember(Project project, User user) {

        this.project = Objects.requireNonNull(project);
        this.user = Objects.requireNonNull(user);

        if (!user.isActive()) {
            throw new IllegalArgumentException(
                "No se puede agregar un usuario inactivo"
            );
        }

        this.membershipStatus = MembershipStatus.ACTIVE;
    }

    @PrePersist
    protected void onCreate() {
        if (this.joinedAt == null) {
            this.joinedAt = Instant.now();
        }
    }

    public void remove() {

        if (this.membershipStatus == MembershipStatus.REMOVED) {
            return;
        }

        this.membershipStatus = MembershipStatus.REMOVED;
        this.removedAt = Instant.now();
    }

    public void reactivate() {

        if (!user.isActive()) {
            throw new IllegalStateException(
                "No se puede reactivar la participación de un usuario inactivo"
            );
        }

        this.membershipStatus = MembershipStatus.ACTIVE;
        this.removedAt = null;
    }

    public boolean isActive() {
        return membershipStatus == MembershipStatus.ACTIVE;
    }

    public Long getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public User getUser() {
        return user;
    }

    public MembershipStatus getMembershipStatus() {
        return membershipStatus;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }

    public Instant getRemovedAt() {
        return removedAt;
    }
}
