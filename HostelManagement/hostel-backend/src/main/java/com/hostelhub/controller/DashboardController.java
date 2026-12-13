package com.hostelhub.controller;

import com.hostelhub.dto.DashboardSummaryResponse;
import com.hostelhub.dto.OccupancyByBlockResponse;
import com.hostelhub.service.DashboardService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public DashboardSummaryResponse getSummary() {
        return dashboardService.getSummary();
    }

    @GetMapping("/occupancy-by-block")
    public List<OccupancyByBlockResponse> getOccupancyByBlock() {
        return dashboardService.getOccupancyByBlock();
    }
}
