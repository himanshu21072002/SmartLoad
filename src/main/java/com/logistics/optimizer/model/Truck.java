package com.logistics.optimizer.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Truck {

    @NotBlank(message = "Truck ID is required")
    private String id;

    @NotNull(message = "Max weight is required")
    @Positive(message = "Max weight must be positive")
    @JsonProperty("max_weight_lbs")
    private Integer maxWeightLbs;

    @NotNull(message = "Max volume is required")
    @Positive(message = "Max volume must be positive")
    @JsonProperty("max_volume_cuft")
    private Integer maxVolumeCuft;
}
