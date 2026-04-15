package io.h2o.medapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class UpdateAdvanceAmountRequest {
    private Long orderId;
    private Long advanceAmount;
}
