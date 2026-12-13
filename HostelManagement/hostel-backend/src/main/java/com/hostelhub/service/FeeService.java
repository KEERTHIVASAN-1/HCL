package com.hostelhub.service;

import com.hostelhub.dto.FeeCreateRequest;
import com.hostelhub.dto.FeePaymentResponse;
import com.hostelhub.dto.FeeResponse;
import com.hostelhub.dto.PaymentCreateRequest;
import com.hostelhub.entity.FeePayment;
import com.hostelhub.entity.FeeRecord;
import com.hostelhub.entity.FeeStatus;
import com.hostelhub.entity.Student;
import com.hostelhub.exception.BusinessRuleViolationException;
import com.hostelhub.exception.ResourceNotFoundException;
import com.hostelhub.repository.FeePaymentRepository;
import com.hostelhub.repository.FeeRecordRepository;
import com.hostelhub.repository.StudentRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FeeService {

    private final FeeRecordRepository feeRepository;
    private final FeePaymentRepository paymentRepository;
    private final StudentRepository studentRepository;
    private final NotificationService notificationService;

    public FeeService(
            FeeRecordRepository feeRepository,
            FeePaymentRepository paymentRepository,
            StudentRepository studentRepository,
            NotificationService notificationService
    ) {
        this.feeRepository = feeRepository;
        this.paymentRepository = paymentRepository;
        this.studentRepository = studentRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<FeeResponse> getAll(Long studentId) {
        List<FeeRecord> fees = studentId == null
                ? feeRepository.findAll()
                : feeRepository.findAllByStudent_IdOrderByDueDateAsc(studentId);
        return fees.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public FeeResponse getById(Long feeId, Long studentId) {
        FeeRecord fee = findFee(feeId);
        ensureStudentCanAccess(fee, studentId);
        return toResponse(fee);
    }

    public FeeResponse create(FeeCreateRequest request) {
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student with ID " + request.studentId() + " was not found."
                ));
        FeeRecord fee = feeRepository.save(new FeeRecord(
                student,
                request.title().trim(),
                request.amount(),
                request.dueDate()
        ));
        notificationService.notifyStudent(
                student.getId(),
                "New fee record",
                "A fee record '" + fee.getTitle() + "' has been added."
        );
        return toResponse(fee);
    }

    public FeeResponse recordOfflinePayment(Long feeId, PaymentCreateRequest request) {
        FeeRecord fee = feeRepository.findByIdForUpdate(feeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fee record with ID " + feeId + " was not found."
                ));
        BigDecimal alreadyPaid = paymentRepository.sumAmountByFeeId(feeId);
        BigDecimal balance = fee.getAmount().subtract(alreadyPaid);
        if (request.amount().compareTo(balance) > 0) {
            throw new BusinessRuleViolationException(
                    "Payment amount exceeds the outstanding fee balance of " + balance + "."
            );
        }
        paymentRepository.save(new FeePayment(
                fee,
                request.amount(),
                request.method(),
                request.reference() == null ? null : request.reference().trim()
        ));
        notificationService.notifyStudent(
                fee.getStudent().getId(),
                "Fee payment recorded",
                "An offline payment of " + request.amount() + " was recorded for '"
                        + fee.getTitle() + "'."
        );
        return toResponse(fee);
    }

    private FeeRecord findFee(Long feeId) {
        return feeRepository.findById(feeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fee record with ID " + feeId + " was not found."
                ));
    }

    private void ensureStudentCanAccess(FeeRecord fee, Long studentId) {
        if (studentId != null && !fee.getStudent().getId().equals(studentId)) {
            throw new ResourceNotFoundException("Fee record was not found.");
        }
    }

    private FeeResponse toResponse(FeeRecord fee) {
        BigDecimal paidAmount = paymentRepository.sumAmountByFeeId(fee.getId());
        BigDecimal balance = fee.getAmount().subtract(paidAmount).max(BigDecimal.ZERO);
        FeeStatus status;
        if (balance.signum() == 0) {
            status = FeeStatus.PAID;
        } else if (paidAmount.signum() > 0) {
            status = FeeStatus.PARTIALLY_PAID;
        } else if (fee.getDueDate().isBefore(LocalDate.now())) {
            status = FeeStatus.OVERDUE;
        } else {
            status = FeeStatus.PENDING;
        }
        List<FeePaymentResponse> payments = paymentRepository
                .findAllByFee_IdOrderByPaidAtDesc(fee.getId())
                .stream()
                .map(FeePaymentResponse::from)
                .toList();
        return new FeeResponse(
                fee.getId(),
                fee.getStudent().getId(),
                fee.getStudent().getFullName(),
                fee.getStudent().getStudentNumber(),
                fee.getTitle(),
                fee.getAmount(),
                paidAmount,
                balance,
                fee.getDueDate(),
                status,
                fee.getCreatedAt(),
                payments
        );
    }
}
