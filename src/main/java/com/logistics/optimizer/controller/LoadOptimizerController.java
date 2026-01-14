package com.logistics.optimizer.controller;

import com.logistics.optimizer.model.OptimizationRequest;
import com.logistics.optimizer.model.OptimizationResponse;
import com.logistics.optimizer.service.LoadOptimizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/load-optimizer")
@RequiredArgsConstructor
@Slf4j
public class LoadOptimizerController {

    private final LoadOptimizationService optimizationService;

    @PostMapping("/optimize")
    public ResponseEntity<OptimizationResponse> optimize(@Valid @RequestBody OptimizationRequest request) {
        log.info("Received optimization request for truck: {}, orders: {}",
                request.getTruck().getId(),
                request.getOrders() != null ? request.getOrders().size() : 0);

        long startTime = System.currentTimeMillis();
        OptimizationResponse response = optimizationService.optimize(request);
        long duration = System.currentTimeMillis() - startTime;

        log.info("Optimization completed in {}ms. Selected {} orders with total payout: {} cents",
                duration,
                response.getSelectedOrderIds().size(),
                response.getTotalPayoutCents());

        return ResponseEntity.ok(response);
    }
}
