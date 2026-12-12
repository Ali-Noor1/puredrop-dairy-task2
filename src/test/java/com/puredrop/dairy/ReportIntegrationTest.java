
package com.puredrop.dairy;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.puredrop.dairy.dto.RouteSummaryDto;
import com.puredrop.dairy.entity.Delivery;
import com.puredrop.dairy.repository.DeliveryRepository;
import com.puredrop.dairy.repository.CustomerRepository;
import com.puredrop.dairy.repository.RouteRepository;
import com.puredrop.dairy.service.ReportService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReportIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private ReportService reportService;


    // Helper method: login and obtain a real JWT

    private String login(String username, String password)
            throws Exception {

        String body = objectMapper.writeValueAsString(
                Map.of(
                        "username", username,
                        "password", password
                )
        );

        String response = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response)
                .get("token")
                .asText();
    }


    // TEST 1: Verify seeded database records

    @Test
    void shouldContainCorrectSeededData() {

        assertThat(routeRepository.count())
                .isEqualTo(5L);

        assertThat(customerRepository.count())
                .isEqualTo(500L);

        assertThat(deliveryRepository.count())
                .isEqualTo(10000L);
    }


    // TEST 2: Successful login

    @Test
    void shouldLoginWithValidCredentials()
            throws Exception {

        String token = login(
                "user",
                "TestUserPassword123"
        );

        assertThat(token).isNotBlank();
    }


    // TEST 3: Incorrect password

    @Test
    void shouldRejectInvalidPassword()
            throws Exception {

        String body = objectMapper.writeValueAsString(
                Map.of(
                        "username", "user",
                        "password", "WrongPassword"
                )
        );

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andExpect(status().isUnauthorized());
    }


    // TEST 4: Missing JWT

    @Test
    void shouldRejectRequestWithoutToken()
            throws Exception {

        mockMvc.perform(
                        get("/api/reports/route-summary")
                )
                .andExpect(status().isUnauthorized());
    }


    // TEST 5: Access report with valid JWT

    @Test
    void shouldReturnReportWithValidToken()
            throws Exception {

        String token = login(
                "user",
                "TestUserPassword123"
        );

        mockMvc.perform(
                        get("/api/reports/route-summary")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(
                        jsonPath("$[0].deliveryCount").value(2000)
                );
    }


    // TEST 6: Invalid JWT

    @Test
    void shouldRejectInvalidToken()
            throws Exception {

        mockMvc.perform(
                        get("/api/reports/route-summary")
                                .header(
                                        "Authorization",
                                        "Bearer invalid-token"
                                )
                )
                .andExpect(status().isUnauthorized());
    }


    // TEST 7: Filtered report

    @Test
    void shouldReturnFilteredReport()
            throws Exception {

        String token = login(
                "user",
                "TestUserPassword123"
        );

        mockMvc.perform(
                        get("/api/reports/filtered-summary")
                                .param("startDate", "2026-11-16")
                                .param("endDate", "2026-11-20")
                                .param("routeId", "1")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(
                        jsonPath("$[0].deliveryCount").value(500)
                );
    }


    // TEST 8: Invalid route ID

    @Test
    void shouldRejectNegativeRouteId()
            throws Exception {

        String token = login(
                "user",
                "TestUserPassword123"
        );

        mockMvc.perform(
                        get("/api/reports/filtered-summary")
                                .param("startDate", "2026-11-16")
                                .param("endDate", "2026-11-20")
                                .param("routeId", "-1")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_PROBLEM_JSON
                        )
                )
                .andExpect(
                        jsonPath("$.errors.routeId").exists()
                );
    }


    // TEST 9: Invalid date range

    @Test
    void shouldRejectInvalidDateRange()
            throws Exception {

        String token = login(
                "user",
                "TestUserPassword123"
        );

        mockMvc.perform(
                        get("/api/reports/filtered-summary")
                                .param("startDate", "2026-12-05")
                                .param("endDate", "2026-11-16")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.errors.endDate").exists()
                );
    }


    // TEST 10: Missing required dates

    @Test
    void shouldRejectMissingDates()
            throws Exception {

        String token = login(
                "user",
                "TestUserPassword123"
        );

        mockMvc.perform(
                        get("/api/reports/filtered-summary")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.errors.startDate").exists()
                )
                .andExpect(
                        jsonPath("$.errors.endDate").exists()
                );
    }


    // TEST 11: USER cannot refresh data

    @Test
    void shouldForbidUserFromRefreshingData()
            throws Exception {

        String token = login(
                "user",
                "TestUserPassword123"
        );

        mockMvc.perform(
                        post("/api/admin/refresh")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isForbidden());
    }


    // TEST 12: ADMIN can refresh data

    @Test
    void shouldAllowAdminToRefreshData()
            throws Exception {

        String token = login(
                "admin",
                "TestAdminPassword123"
        );

        mockMvc.perform(
                        post("/api/admin/refresh")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.deliveryCount").value(10000)
                );

        assertThat(deliveryRepository.count())
                .isEqualTo(10000L);
    }


    // TEST 13: Repeated refresh prevents duplicates

    @Test
    void shouldNotDuplicateDeliveryRecords()
            throws Exception {

        String token = login(
                "admin",
                "TestAdminPassword123"
        );

        for (int i = 0; i < 2; i++) {

            mockMvc.perform(
                            post("/api/admin/refresh")
                                    .header(
                                            "Authorization",
                                            "Bearer " + token
                                    )
                    )
                    .andExpect(status().isOk())
                    .andExpect(
                            jsonPath("$.deliveryCount").value(10000)
                    );
        }

        assertThat(deliveryRepository.count())
                .isEqualTo(10000L);

        assertThat(customerRepository.count())
                .isEqualTo(500L);

        assertThat(routeRepository.count())
                .isEqualTo(5L);
    }


    // TEST 14: Verify report accuracy

    @Test
    void shouldReturnAccurateReportTotals() {

        List<RouteSummaryDto> summaries =
                reportService.getRouteSummary();

        BigDecimal reportedLitres = summaries.stream()
                .map(RouteSummaryDto::getTotalLitres)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal actualLitres =
                deliveryRepository.findAll()
                        .stream()
                        .map(Delivery::getLitres)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(reportedLitres)
                .isEqualByComparingTo(actualLitres);

        assertThat(summaries)
                .hasSize(5);

        assertThat(summaries)
                .allSatisfy(summary ->
                        assertThat(summary.getDeliveryCount())
                                .isEqualTo(2000L)
                );
    }


    // TEST 15: Verify planted weekly pattern

    @Test
    void shouldDeliverMoreMilkOnWeekends() {

        List<Delivery> deliveries =
                deliveryRepository.findAll();

        double weekdayAverage = deliveries.stream()
                .filter(d -> !isWeekend(d))
                .mapToDouble(d ->
                        d.getLitres().doubleValue())
                .average()
                .orElseThrow();

        double weekendAverage = deliveries.stream()
                .filter(this::isWeekend)
                .mapToDouble(d ->
                        d.getLitres().doubleValue())
                .average()
                .orElseThrow();

        assertThat(weekendAverage)
                .isGreaterThan(weekdayAverage);

        assertThat(weekdayAverage)
                .isBetween(1.50, 2.50);

        assertThat(weekendAverage)
                .isBetween(2.50, 3.50);
    }

    private boolean isWeekend(Delivery delivery) {

        DayOfWeek day = delivery
                .getDeliveryDate()
                .getDayOfWeek();

        return day == DayOfWeek.SATURDAY
                || day == DayOfWeek.SUNDAY;
    }
}
