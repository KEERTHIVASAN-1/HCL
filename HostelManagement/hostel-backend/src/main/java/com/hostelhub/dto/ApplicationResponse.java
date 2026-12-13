package com.hostelhub.dto;

import com.hostelhub.entity.AccommodationApplication;
import com.hostelhub.entity.ApplicationStatus;
import java.time.Instant;

public record ApplicationResponse(
        Long id,
        Long studentId,
        String studentName,
        String studentNumber,
        Long preferredBlockId,
        String preferredBlockName,
        String reason,
        ApplicationStatus status,
        String reviewNote,
        Instant submittedAt,
        Instant reviewedAt
) {

    public static ApplicationResponse from(AccommodationApplication application) {
        return new ApplicationResponse(
                application.getId(),
                application.getStudent().getId(),
                application.getStudent().getFullName(),
                application.getStudent().getStudentNumber(),
                application.getPreferredBlock() == null
                        ? null
                        : application.getPreferredBlock().getId(),
                application.getPreferredBlock() == null
                        ? null
                        : application.getPreferredBlock().getName(),
                application.getReason(),
                application.getStatus(),
                application.getReviewNote(),
                application.getSubmittedAt(),
                application.getReviewedAt()
        );
    }
}
