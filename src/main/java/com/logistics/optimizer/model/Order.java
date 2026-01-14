package com.logistics.optimizer.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @NotBlank(message = "Order ID is required")
    private String id;

    @NotNull(message = "Payout is required")
    @Positive(message = "Payout must be positive")
    @JsonProperty("payout_cents")
    private Long payoutCents;

    @NotNull(message = "Weight is required")
    @Positive(message = "Weight must be positive")
    @JsonProperty("weight_lbs")
    private Integer weightLbs;

    @NotNull(message = "Volume is required")
    @Positive(message = "Volume must be positive")
    @JsonProperty("volume_cuft")
    private Integer volumeCuft;

    @NotBlank(message = "Origin is required")
    private String origin;

    @NotBlank(message = "Destination is required")
    private String destination;

    @NotNull(message = "Pickup date is required")
    @JsonProperty("pickup_date")
    private LocalDate pickupDate;

    @NotNull(message = "Delivery date is required")
    @JsonProperty("delivery_date")
    private LocalDate deliveryDate;

    @NotNull(message = "Hazmat flag is required")
    @JsonProperty("is_hazmat")
    private Boolean isHazmat;

    public boolean isCompatibleWith(Order other) {
        // Same origin and destination
        if (!this.origin.equalsIgnoreCase(other.origin) ||
            !this.destination.equalsIgnoreCase(other.destination)) {
            return false;
        }

        // Hazmat cannot be mixed with non-hazmat
        if (this.isHazmat != other.isHazmat) {
            return false;
        }

        // Simple time window check: pickup <= delivery for both
        // No overlapping conflicts (simplified as per requirements)
        return !this.deliveryDate.isBefore(this.pickupDate) &&
               !other.deliveryDate.isBefore(other.pickupDate);
    }
}
