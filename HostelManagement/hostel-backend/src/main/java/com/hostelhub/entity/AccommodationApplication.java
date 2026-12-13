package com.hostelhub.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

@Entity
@Table(name = "accommodation_application")
public class AccommodationApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "preferred_block_id")
    private HostelBlock preferredBlock;

    @NotBlank
    @Size(max = 1000)
    @Column(nullable = false, length = 1000)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    @Size(max = 1000)
    @Column(name = "review_note", length = 1000)
    private String reviewNote;

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt = Instant.now();

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    protected AccommodationApplication() {
    }

    public AccommodationApplication(Student student, HostelBlock preferredBlock, String reason) {
        this.student = student;
        this.preferredBlock = preferredBlock;
        this.reason = reason;
    }

    public Long getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public HostelBlock getPreferredBlock() {
        return preferredBlock;
    }

    public String getReason() {
        return reason;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public String getReviewNote() {
        return reviewNote;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public void review(ApplicationStatus status, String reviewNote) {
        this.status = status;
        this.reviewNote = reviewNote;
        this.reviewedAt = Instant.now();
    }
}
