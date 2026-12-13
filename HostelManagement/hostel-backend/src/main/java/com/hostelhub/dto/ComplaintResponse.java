package com.hostelhub.dto;

import com.hostelhub.entity.Complaint;
import com.hostelhub.entity.ComplaintStatus;
import java.time.Instant;

public record ComplaintResponse(
        Long id,
        Long studentId,
        String studentName,
        String studentNumber,
        String subject,
        String description,
        ComplaintStatus status,
        Instant createdAt,
        Instant updatedAt
) {

    public static ComplaintResponse from(Complaint complaint) {
        return new ComplaintResponse(
                complaint.getId(),
                complaint.getStudent().getId(),
                complaint.getStudent().getFullName(),
                complaint.getStudent().getStudentNumber(),
                complaint.getSubject(),
                complaint.getDescription(),
                complaint.getStatus(),
                complaint.getCreatedAt(),
                complaint.getUpdatedAt()
        );
    }
}
