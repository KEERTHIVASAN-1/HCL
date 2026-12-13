package com.hostelhub.service;

import com.hostelhub.dto.DashboardSummaryResponse;
import com.hostelhub.dto.OccupancyByBlockResponse;
import com.hostelhub.entity.ComplaintStatus;
import com.hostelhub.entity.FeeRecord;
import com.hostelhub.entity.HostelBlock;
import com.hostelhub.entity.Room;
import com.hostelhub.repository.AccommodationApplicationRepository;
import com.hostelhub.repository.ComplaintRepository;
import com.hostelhub.repository.FeePaymentRepository;
import com.hostelhub.repository.FeeRecordRepository;
import com.hostelhub.repository.HostelBlockRepository;
import com.hostelhub.repository.RoomRepository;
import com.hostelhub.repository.StudentRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final HostelBlockRepository hostelBlockRepository;
    private final RoomRepository roomRepository;
    private final StudentRepository studentRepository;
    private final AccommodationApplicationRepository applicationRepository;
    private final ComplaintRepository complaintRepository;
    private final FeeRecordRepository feeRecordRepository;
    private final FeePaymentRepository feePaymentRepository;

    public DashboardService(
            HostelBlockRepository hostelBlockRepository,
            RoomRepository roomRepository,
            StudentRepository studentRepository,
            AccommodationApplicationRepository applicationRepository,
            ComplaintRepository complaintRepository,
            FeeRecordRepository feeRecordRepository,
            FeePaymentRepository feePaymentRepository
    ) {
        this.hostelBlockRepository = hostelBlockRepository;
        this.roomRepository = roomRepository;
        this.studentRepository = studentRepository;
        this.applicationRepository = applicationRepository;
        this.complaintRepository = complaintRepository;
        this.feeRecordRepository = feeRecordRepository;
        this.feePaymentRepository = feePaymentRepository;
    }

    public DashboardSummaryResponse getSummary() {
        long totalCapacity = roomRepository.sumCapacity();
        long occupiedBeds = studentRepository.countByRoomIsNotNull();
        return new DashboardSummaryResponse(
                hostelBlockRepository.count(),
                roomRepository.count(),
                studentRepository.count(),
                occupiedBeds,
                totalCapacity,
                Math.max(totalCapacity - occupiedBeds, 0),
                applicationRepository.countByStatus(
                        com.hostelhub.entity.ApplicationStatus.PENDING
                ),
                complaintRepository.countByStatus(ComplaintStatus.SUBMITTED)
                        + complaintRepository.countByStatus(ComplaintStatus.IN_PROGRESS),
                getOutstandingFees()
        );
    }

    public List<OccupancyByBlockResponse> getOccupancyByBlock() {
        Map<Long, BlockTotals> totals = new LinkedHashMap<>();
        for (HostelBlock block : hostelBlockRepository.findAll()) {
            totals.put(block.getId(), new BlockTotals(block.getName()));
        }
        for (Room room : roomRepository.findAll()) {
            BlockTotals blockTotals = totals.get(room.getHostelBlock().getId());
            if (blockTotals != null) {
                blockTotals.capacity += room.getCapacity();
                blockTotals.occupied += studentRepository.countByRoom_Id(room.getId());
            }
        }
        List<OccupancyByBlockResponse> response = new ArrayList<>();
        totals.values().forEach(total -> response.add(
                new OccupancyByBlockResponse(total.name, total.occupied, total.capacity)
        ));
        return response;
    }

    private BigDecimal getOutstandingFees() {
        BigDecimal total = BigDecimal.ZERO;
        for (FeeRecord fee : feeRecordRepository.findAll()) {
            BigDecimal paid = feePaymentRepository.sumAmountByFeeId(fee.getId());
            total = total.add(fee.getAmount().subtract(paid).max(BigDecimal.ZERO));
        }
        return total;
    }

    private static final class BlockTotals {

        private final String name;
        private long occupied;
        private long capacity;

        private BlockTotals(String name) {
            this.name = name;
        }
    }
}
