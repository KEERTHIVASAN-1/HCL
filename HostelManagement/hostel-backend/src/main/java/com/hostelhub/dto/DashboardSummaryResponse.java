package com.hostelhub.dto;

import java.math.BigDecimal;

public record DashboardSummaryResponse(
        long hostelBlocks,
        long rooms,
        long students,
        long occupiedBeds,
        long totalCapacity,
        long availableBeds,
        long pendingApplications,
        long openComplaints,
        BigDecimal outstandingFees
) {
}
