package com.stockalert.alert_service.dto;

import com.stockalert.alert_service.entity.Alert.ConditionType;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class AlertRequest {

    @NotBlank
    private String symbol;

    @NotNull
    private ConditionType conditionType;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal threshold;
}