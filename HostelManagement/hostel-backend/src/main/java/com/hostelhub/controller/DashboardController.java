package com.hostelhub.controller;

import com.hostelhub.dto.DashboardSummaryResponse;
import com.hostelhub.dto.OccupancyByBlockResponse;
import com.hostelhub.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Administrative hostel occupancy summaries")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get dashboard summary", description = "Requires the ADMIN or WARDEN role.")
    public DashboardSummaryResponse getSummary() {
        return dashboardService.getSummary();
    }

    @GetMapping("/occupancy-by-block")
    @Operation(summary = "Get occupancy grouped by block", description = "Requires the ADMIN or WARDEN role.")
    public List<OccupancyByBlockResponse> getOccupancyByBlock() {
        return dashboardService.getOccupancyByBlock();
    }
}
