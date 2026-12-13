package com.hostelhub.service;

import com.hostelhub.dto.ComplaintCreateRequest;
import com.hostelhub.dto.ComplaintResponse;
import com.hostelhub.entity.Complaint;
import com.hostelhub.entity.ComplaintStatus;
import com.hostelhub.entity.Student;
import com.hostelhub.exception.BusinessRuleViolationException;
import com.hostelhub.exception.ResourceNotFoundException;
import com.hostelhub.repository.ComplaintRepository;
import com.hostelhub.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final StudentRepository studentRepository;
    private final NotificationService notificationService;

    public ComplaintService(
            ComplaintRepository complaintRepository,
            StudentRepository studentRepository,
            NotificationService notificationService
    ) {
        this.complaintRepository = complaintRepository;
        this.studentRepository = studentRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getAll(Long studentId) {
        List<Complaint> complaints = studentId == null
                ? complaintRepository.findAll()
                : complaintRepository.findAllByStudent_IdOrderByCreatedAtDesc(studentId);
        return complaints.stream().map(ComplaintResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ComplaintResponse getById(Long complaintId, Long studentId) {
        Complaint complaint = findComplaint(complaintId);
        ensureStudentCanAccess(complaint, studentId);
        return ComplaintResponse.from(complaint);
    }

    public ComplaintResponse create(Long studentId, ComplaintCreateRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student profile was not found."
                ));
        Complaint complaint = complaintRepository.save(new Complaint(
                student,
                request.subject().trim(),
                request.description().trim()
        ));
        notificationService.notifyStaff(
                "New student complaint",
                "A complaint was submitted by " + student.getFullName() + "."
        );
        return ComplaintResponse.from(complaint);
    }

    public ComplaintResponse updateStatus(Long complaintId, ComplaintStatus status) {
        if (status == ComplaintStatus.SUBMITTED) {
            throw new BusinessRuleViolationException(
                    "A complaint status cannot be changed back to submitted."
            );
        }
        Complaint complaint = complaintRepository.findByIdForUpdate(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Complaint with ID " + complaintId + " was not found."
                ));
        if (complaint.getStatus() == ComplaintStatus.CLOSED
                && status != ComplaintStatus.CLOSED) {
            throw new BusinessRuleViolationException("A closed complaint cannot be reopened.");
        }
        ComplaintStatus previousStatus = complaint.getStatus();
        complaint.setStatus(status);
        Complaint updated = complaintRepository.save(complaint);
        if (previousStatus != status) {
            notificationService.notifyStudent(
                    updated.getStudent().getId(),
                    "Complaint status updated",
                    "Your complaint '" + updated.getSubject() + "' is now " + status + "."
            );
        }
        return ComplaintResponse.from(updated);
    }

    private Complaint findComplaint(Long id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Complaint with ID " + id + " was not found."
                ));
    }

    private void ensureStudentCanAccess(Complaint complaint, Long studentId) {
        if (studentId != null && !complaint.getStudent().getId().equals(studentId)) {
            throw new ResourceNotFoundException("Complaint was not found.");
        }
    }
}
