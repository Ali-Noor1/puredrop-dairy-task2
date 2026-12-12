
package com.puredrop.dairy.controller;

import com.puredrop.dairy.dto.RefreshResponse;
import com.puredrop.dairy.service.DataRefreshService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final DataRefreshService dataRefreshService;

    public AdminController(
            DataRefreshService dataRefreshService) {

        this.dataRefreshService = dataRefreshService;
    }

    @PostMapping("/refresh")
    public RefreshResponse refreshData() {

        long deliveryCount =
                dataRefreshService.refreshData();

        return new RefreshResponse(
                "Delivery data refreshed successfully",
                deliveryCount
        );
    }
}
