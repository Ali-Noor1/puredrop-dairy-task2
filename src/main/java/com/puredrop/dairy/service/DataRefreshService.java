
package com.puredrop.dairy.service;

import com.puredrop.dairy.entity.Customer;
import com.puredrop.dairy.entity.Delivery;
import com.puredrop.dairy.repository.CustomerRepository;
import com.puredrop.dairy.repository.DeliveryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class DataRefreshService {

    private final CustomerRepository customerRepository;
    private final DeliveryRepository deliveryRepository;

    public DataRefreshService(
            CustomerRepository customerRepository,
            DeliveryRepository deliveryRepository) {

        this.customerRepository = customerRepository;
        this.deliveryRepository = deliveryRepository;
    }

    @Transactional
    public synchronized long refreshData() {

        // Retrieve customers in a consistent order
        List<Customer> customers =
                customerRepository.findAll(
                        org.springframework.data.domain.Sort.by("id")
                );

        if (customers.size() != 500) {
            throw new IllegalStateException(
                    "Expected exactly 500 customers"
            );
        }

        // Remove existing delivery records
        deliveryRepository.deleteAllInBatch();

        // Generate new delivery records
        List<Delivery> deliveries = new ArrayList<>();

        Random random = new Random(42);

        LocalDate startDate =
                LocalDate.of(2026, 11, 16);

        for (int day = 0; day < 20; day++) {

            LocalDate deliveryDate =
                    startDate.plusDays(day);

            DayOfWeek dayOfWeek =
                    deliveryDate.getDayOfWeek();

            boolean weekend =
                    dayOfWeek == DayOfWeek.SATURDAY ||
                            dayOfWeek == DayOfWeek.SUNDAY;

            for (Customer customer : customers) {

                int hundredths =
                        150 + random.nextInt(101);

                if (weekend) {
                    hundredths += 100;
                }

                BigDecimal litres =
                        BigDecimal.valueOf(hundredths, 2);

                Delivery delivery = new Delivery(
                        deliveryDate,
                        litres,
                        customer,
                        customer.getRoute()
                );

                deliveries.add(delivery);
            }
        }

        deliveryRepository.saveAll(deliveries);

        return deliveryRepository.count();
    }
}
