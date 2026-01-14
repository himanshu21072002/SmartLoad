package com.logistics.optimizer.service;

import com.logistics.optimizer.model.OptimizationRequest;
import com.logistics.optimizer.model.OptimizationResponse;
import com.logistics.optimizer.model.Order;
import com.logistics.optimizer.model.Truck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoadOptimizationServiceTest {

    private LoadOptimizationService service;

    @BeforeEach
    void setUp() {
        service = new LoadOptimizationService();
    }

    @Test
    void testBasicOptimization() {
        Truck truck = Truck.builder()
                .id("truck-123")
                .maxWeightLbs(44000)
                .maxVolumeCuft(3000)
                .build();

        List<Order> orders = Arrays.asList(
                createOrder("ord-001", 250000L, 18000, 1200, false),
                createOrder("ord-002", 180000L, 12000, 900, false),
                createOrder("ord-003", 320000L, 30000, 1800, true)
        );

        OptimizationRequest request = OptimizationRequest.builder()
                .truck(truck)
                .orders(orders)
                .build();

        OptimizationResponse response = service.optimize(request);

        assertNotNull(response);
        assertEquals("truck-123", response.getTruckId());
        assertEquals(430000L, response.getTotalPayoutCents());
        assertTrue(response.getSelectedOrderIds().contains("ord-001"));
        assertTrue(response.getSelectedOrderIds().contains("ord-002"));
        assertFalse(response.getSelectedOrderIds().contains("ord-003"));
        assertEquals(30000, response.getTotalWeightLbs());
        assertEquals(2100, response.getTotalVolumeCuft());
    }

    @Test
    void testEmptyOrders() {
        Truck truck = Truck.builder()
                .id("truck-456")
                .maxWeightLbs(44000)
                .maxVolumeCuft(3000)
                .build();

        OptimizationRequest request = OptimizationRequest.builder()
                .truck(truck)
                .orders(Collections.emptyList())
                .build();

        OptimizationResponse response = service.optimize(request);

        assertNotNull(response);
        assertEquals("truck-456", response.getTruckId());
        assertEquals(0L, response.getTotalPayoutCents());
        assertTrue(response.getSelectedOrderIds().isEmpty());
    }

    @Test
    void testSingleOrder() {
        Truck truck = Truck.builder()
                .id("truck-789")
                .maxWeightLbs(44000)
                .maxVolumeCuft(3000)
                .build();

        List<Order> orders = Collections.singletonList(
                createOrder("ord-solo", 100000L, 5000, 500, false)
        );

        OptimizationRequest request = OptimizationRequest.builder()
                .truck(truck)
                .orders(orders)
                .build();

        OptimizationResponse response = service.optimize(request);

        assertNotNull(response);
        assertEquals(1, response.getSelectedOrderIds().size());
        assertEquals("ord-solo", response.getSelectedOrderIds().get(0));
        assertEquals(100000L, response.getTotalPayoutCents());
    }

    @Test
    void testWeightConstraintViolation() {
        Truck truck = Truck.builder()
                .id("truck-small")
                .maxWeightLbs(10000)
                .maxVolumeCuft(3000)
                .build();

        List<Order> orders = Arrays.asList(
                createOrder("ord-heavy1", 100000L, 8000, 500, false),
                createOrder("ord-heavy2", 100000L, 8000, 500, false)
        );

        OptimizationRequest request = OptimizationRequest.builder()
                .truck(truck)
                .orders(orders)
                .build();

        OptimizationResponse response = service.optimize(request);

        assertNotNull(response);
        assertEquals(1, response.getSelectedOrderIds().size());
        assertEquals(100000L, response.getTotalPayoutCents());
    }

    @Test
    void testVolumeConstraintViolation() {
        Truck truck = Truck.builder()
                .id("truck-compact")
                .maxWeightLbs(44000)
                .maxVolumeCuft(1000)
                .build();

        List<Order> orders = Arrays.asList(
                createOrder("ord-bulky1", 100000L, 5000, 700, false),
                createOrder("ord-bulky2", 100000L, 5000, 700, false)
        );

        OptimizationRequest request = OptimizationRequest.builder()
                .truck(truck)
                .orders(orders)
                .build();

        OptimizationResponse response = service.optimize(request);

        assertNotNull(response);
        assertEquals(1, response.getSelectedOrderIds().size());
    }

    @Test
    void testHazmatIsolation() {
        Truck truck = Truck.builder()
                .id("truck-hazmat")
                .maxWeightLbs(44000)
                .maxVolumeCuft(3000)
                .build();

        List<Order> orders = Arrays.asList(
                createOrder("ord-regular", 200000L, 10000, 800, false),
                createOrder("ord-hazmat", 300000L, 15000, 1000, true)
        );

        OptimizationRequest request = OptimizationRequest.builder()
                .truck(truck)
                .orders(orders)
                .build();

        OptimizationResponse response = service.optimize(request);

        assertNotNull(response);
        // Should select the higher paying hazmat order
        assertEquals(300000L, response.getTotalPayoutCents());
        assertTrue(response.getSelectedOrderIds().contains("ord-hazmat"));
    }

    @Test
    void testMultipleCompatibleOrders() {
        Truck truck = Truck.builder()
                .id("truck-multi")
                .maxWeightLbs(44000)
                .maxVolumeCuft(3000)
                .build();

        List<Order> orders = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            orders.add(createOrder("ord-" + i, 50000L, 5000, 400, false));
        }

        OptimizationRequest request = OptimizationRequest.builder()
                .truck(truck)
                .orders(orders)
                .build();

        OptimizationResponse response = service.optimize(request);

        assertNotNull(response);
        // Should fit multiple orders
        assertTrue(response.getSelectedOrderIds().size() > 1);
        assertTrue(response.getTotalWeightLbs() <= 44000);
        assertTrue(response.getTotalVolumeCuft() <= 3000);
    }

    @Test
    void testUtilizationPercentages() {
        Truck truck = Truck.builder()
                .id("truck-util")
                .maxWeightLbs(10000)
                .maxVolumeCuft(1000)
                .build();

        List<Order> orders = Collections.singletonList(
                createOrder("ord-half", 100000L, 5000, 500, false)
        );

        OptimizationRequest request = OptimizationRequest.builder()
                .truck(truck)
                .orders(orders)
                .build();

        OptimizationResponse response = service.optimize(request);

        assertNotNull(response);
        assertEquals(50.0, response.getUtilizationWeightPercent());
        assertEquals(50.0, response.getUtilizationVolumePercent());
    }

    private Order createOrder(String id, Long payout, int weight, int volume, boolean hazmat) {
        return Order.builder()
                .id(id)
                .payoutCents(payout)
                .weightLbs(weight)
                .volumeCuft(volume)
                .origin("Los Angeles, CA")
                .destination("Dallas, TX")
                .pickupDate(LocalDate.of(2025, 12, 5))
                .deliveryDate(LocalDate.of(2025, 12, 9))
                .isHazmat(hazmat)
                .build();
    }
}
