
package com.puredrop.dairy.service;

import com.puredrop.dairy.dto.ReportRequest;
import com.puredrop.dairy.dto.RouteSummaryDto;
import com.puredrop.dairy.repository.DeliveryRepository;
import com.puredrop.dairy.repository.RouteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReportService {

    private final DeliveryRepository deliveryRepository;
    private final RouteRepository routeRepository;

    public ReportService(
            DeliveryRepository deliveryRepository,
            RouteRepository routeRepository) {

        this.deliveryRepository = deliveryRepository;
        this.routeRepository = routeRepository;
    }

    // Original Task 1 functionality
    @Transactional(readOnly = true)
    public List<RouteSummaryDto> getRouteSummary() {

        return deliveryRepository.getRouteSummary();
    }

    // Task 2 filtered reporting
    @Transactional(readOnly = true)
    public List<RouteSummaryDto> getFilteredRouteSummary(
            ReportRequest request) {

        if (request.getRouteId() != null &&
                !routeRepository.existsById(request.getRouteId())) {

            throw new IllegalArgumentException(
                    "Route ID does not exist"
            );
        }

        return deliveryRepository.getFilteredRouteSummary(
                request.getStartDate(),
                request.getEndDate(),
                request.getRouteId()
        );
    }
}
