package com.trading.models;

import java.math.BigDecimal;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class RoiModel {
	private BigDecimal times;
    private String currency;
    private BigDecimal percentage;
}
