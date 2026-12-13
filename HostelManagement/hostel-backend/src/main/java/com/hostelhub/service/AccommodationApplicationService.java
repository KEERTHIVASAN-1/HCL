package com.hostelhub.service;

import com.hostelhub.dto.ApplicationCreateRequest;
import com.hostelhub.dto.ApplicationResponse;
import com.hostelhub.dto.ApplicationReviewRequest;
import com.hostelhub.entity.AccommodationApplication;
import com.hostelhub.entity.ApplicationStatus;
import com.hostelhub.entity.HostelBlock;
import com.hostelhub.entity.Student;
import com.hostelhub.exception.BusinessRuleViolationException;
import com.hostelhub.exception.ResourceNotFoundException;
import com.hostelhub.repository.AccommodationApplicationRepository;
import com.hostelhub.repository.HostelBlockRepository;
import com.hostelhub.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AccommodationApplicationService {

    private final AccommodationApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final HostelBlockRepository hostelBlockRepository;
    private final NotificationService notificationService;

    public AccommodationApplicationService(
            AccommodationApplicationRepository applicationRepository,
            StudentRepository studentRepository,
            HostelBlockRepository hostelBlockRepository,
            NotificationService notificationService
    ) {
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.hostelBlockRepository = hostelBlockRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getAll(Long studentId) {
        List<AccommodationApplication> applications = studentId == null
                ? applicationRepository.findAll()
                : applicationRepository.findAllByStudent_IdOrderBySubmittedAtDesc(studentId);
        return applications.stream().map(ApplicationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getById(Long applicationId, Long studentId) {
        AccommodationApplication application = findApplication(applicationId);
        ensureStudentCanAccess(application, studentId);
        return ApplicationResponse.from(application);
    }

    public ApplicationResponse create(Long studentId, ApplicationCreateRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile was not found."));
        HostelBlock preferredBlock = request.preferredBlockId() == null
                ? null
                : hostelBlockRepository.findById(request.preferredBlockId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Hostel block with ID " + request.preferredBlockId()
                                        + " was not found."
                        ));
        AccommodationApplication application = applicationRepository.save(
                new AccommodationApplication(student, preferredBlock, request.reason().trim())
        );
        notificationService.notifyStaff(
                "New accommodation application",
                "An accommodation application was submitted by " + student.getFullName() + "."
        );
        return ApplicationResponse.from(application);
    }

    public ApplicationResponse review(Long applicationId, ApplicationReviewRequest request) {
        if (request.status() == ApplicationStatus.PENDING) {
            throw new BusinessRuleViolationException(
                    "An application can only be reviewed as approved or rejected."
            );
        }
        AccommodationApplication application = applicationRepository.findByIdForUpdate(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Application with ID " + applicationId + " was not found."
                ));
        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new BusinessRuleViolationException("This application has already been reviewed.");
        }
        application.review(request.status(), request.reviewNote());
        AccommodationApplication updated = applicationRepository.save(application);
        notificationService.notifyStudent(
                updated.getStudent().getId(),
                "Accommodation application reviewed",
                "Your accommodation application was " + request.status().name().toLowerCase() + "."
        );
        return ApplicationResponse.from(updated);
    }

    private AccommodationApplication findApplication(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Application with ID " + id + " was not found."
                ));
    }

    private void ensureStudentCanAccess(AccommodationApplication application, Long studentId) {
        if (studentId != null && !application.getStudent().getId().equals(studentId)) {
            throw new ResourceNotFoundException("Application was not found.");
        }
    }
}
