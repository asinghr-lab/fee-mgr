package com.discover.schoolfee.identity.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "student_accounts",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_student_accounts_user",
            columnNames = "user_id"
        ),
        @UniqueConstraint(
            name = "uk_student_accounts_student",
            columnNames = "student_id"
        )
    }
)
public class StudentAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * Deliberately no JPA relationship to School.Student.
     *
     * Identity must not depend upon the School module.
     */
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status = UserStatus.ACTIVE;

    private LocalDateTime provisionedAt;

    protected StudentAccount() {
    }

    public StudentAccount(
            Long studentId,
            User user,
            LocalDateTime provisionedAt) {

        this.studentId = studentId;
        this.user = user;
        this.provisionedAt = provisionedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public User getUser() {
        return user;
    }

    public UserStatus getStatus() {
        return status;
    }

    public LocalDateTime getProvisionedAt() {
        return provisionedAt;
    }
}