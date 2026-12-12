
package com.puredrop.dairy.repository;

import com.puredrop.dairy.entity.Delivery;
import com.puredrop.dairy.dto.RouteSummaryDto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DeliveryRepository
        extends JpaRepository<Delivery, Long> {

    // Original Task 1 query
    @Query("""
        SELECT new com.puredrop.dairy.dto.RouteSummaryDto(
            d.route.name,
            SUM(d.litres),
            COUNT(d.id)
        )
        FROM Delivery d
        GROUP BY d.route.id, d.route.name
        ORDER BY d.route.name
        """)
    List<RouteSummaryDto> getRouteSummary();


    // Task 2 filtered reporting query
    @Query("""
        SELECT new com.puredrop.dairy.dto.RouteSummaryDto(
            d.route.name,
            SUM(d.litres),
            COUNT(d.id)
        )
        FROM Delivery d
        WHERE d.deliveryDate BETWEEN :startDate AND :endDate
        AND (:routeId IS NULL OR d.route.id = :routeId)
        GROUP BY d.route.id, d.route.name
        ORDER BY d.route.name
        """)
    List<RouteSummaryDto> getFilteredRouteSummary(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("routeId") Long routeId
    );
}
