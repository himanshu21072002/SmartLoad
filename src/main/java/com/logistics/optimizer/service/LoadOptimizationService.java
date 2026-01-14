package com.logistics.optimizer.service;

import com.logistics.optimizer.model.OptimizationRequest;
import com.logistics.optimizer.model.OptimizationResponse;
import com.logistics.optimizer.model.Order;
import com.logistics.optimizer.model.Truck;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
public class LoadOptimizationService {

    private static class Solution {
        long mask;
        long totalPayout;
        int totalWeight;
        int totalVolume;
        List<String> orderIds;

        Solution(long mask, long totalPayout, int totalWeight, int totalVolume, List<String> orderIds) {
            this.mask = mask;
            this.totalPayout = totalPayout;
            this.totalWeight = totalWeight;
            this.totalVolume = totalVolume;
            this.orderIds = orderIds;
        }
    }

    public OptimizationResponse optimize(OptimizationRequest request) {
        Truck truck = request.getTruck();
        List<Order> orders = request.getOrders();

        if (orders == null || orders.isEmpty()) {
            return buildEmptyResponse(truck.getId());
        }

        // Group orders by route and hazmat status
        Map<String, List<Order>> compatibilityGroups = groupByCompatibility(orders);

        // Find optimal solution across all groups
        Solution bestSolution = null;

        for (Map.Entry<String, List<Order>> entry : compatibilityGroups.entrySet()) {
            List<Order> group = entry.getValue();
            Solution groupSolution = findOptimalSubset(group, truck);

            if (bestSolution == null || groupSolution.totalPayout > bestSolution.totalPayout) {
                bestSolution = groupSolution;
            }
        }

        if (bestSolution == null || bestSolution.orderIds.isEmpty()) {
            return buildEmptyResponse(truck.getId());
        }

        return buildResponse(truck, bestSolution);
    }

    private Map<String, List<Order>> groupByCompatibility(List<Order> orders) {
        Map<String, List<Order>> groups = new HashMap<>();

        for (Order order : orders) {
            String key = createCompatibilityKey(order);
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(order);
        }

        return groups;
    }

    private String createCompatibilityKey(Order order) {
        return String.format("%s|%s|%s",
                order.getOrigin().toLowerCase().trim(),
                order.getDestination().toLowerCase().trim(),
                order.getIsHazmat());
    }

    private Solution findOptimalSubset(List<Order> orders, Truck truck) {
        int n = orders.size();

        if (n == 0) {
            return new Solution(0, 0, 0, 0, Collections.emptyList());
        }

        // Use dynamic programming with bitmask
        // For n <= 22, we can explore all 2^n combinations efficiently
        long maxMask = 1L << n;
        Solution bestSolution = new Solution(0, 0, 0, 0, Collections.emptyList());

        // Iterate through all possible combinations
        for (long mask = 1; mask < maxMask; mask++) {
            int totalWeight = 0;
            int totalVolume = 0;
            long totalPayout = 0;
            List<String> selectedIds = new ArrayList<>();
            boolean valid = true;

            // Calculate totals for this combination
            for (int i = 0; i < n; i++) {
                if ((mask & (1L << i)) != 0) {
                    Order order = orders.get(i);
                    totalWeight += order.getWeightLbs();
                    totalVolume += order.getVolumeCuft();
                    totalPayout += order.getPayoutCents();
                    selectedIds.add(order.getId());

                    // Early termination if constraints violated
                    if (totalWeight > truck.getMaxWeightLbs() ||
                        totalVolume > truck.getMaxVolumeCuft()) {
                        valid = false;
                        break;
                    }
                }
            }

            // Update best solution if this is better and valid
            if (valid && totalPayout > bestSolution.totalPayout) {
                bestSolution = new Solution(mask, totalPayout, totalWeight, totalVolume, selectedIds);
            }
        }

        return bestSolution;
    }

    private OptimizationResponse buildResponse(Truck truck, Solution solution) {
        double weightUtilization = (solution.totalWeight * 100.0) / truck.getMaxWeightLbs();
        double volumeUtilization = (solution.totalVolume * 100.0) / truck.getMaxVolumeCuft();

        return OptimizationResponse.builder()
                .truckId(truck.getId())
                .selectedOrderIds(solution.orderIds)
                .totalPayoutCents(solution.totalPayout)
                .totalWeightLbs(solution.totalWeight)
                .totalVolumeCuft(solution.totalVolume)
                .utilizationWeightPercent(Math.round(weightUtilization * 100.0) / 100.0)
                .utilizationVolumePercent(Math.round(volumeUtilization * 100.0) / 100.0)
                .build();
    }

    private OptimizationResponse buildEmptyResponse(String truckId) {
        return OptimizationResponse.builder()
                .truckId(truckId)
                .selectedOrderIds(Collections.emptyList())
                .totalPayoutCents(0L)
                .totalWeightLbs(0)
                .totalVolumeCuft(0)
                .utilizationWeightPercent(0.0)
                .utilizationVolumePercent(0.0)
                .build();
    }
}
