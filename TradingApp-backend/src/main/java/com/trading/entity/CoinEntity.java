package com.trading.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.trading.models.RoiModel;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "TA_CRYPTO_COINGECKO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoinEntity {

    @Id
    @Column(name = "ID", nullable = false)
    @JsonProperty("id")
    private String id;

    @Column(name = "SYMBOL")
    @JsonProperty("symbol")
    private String symbol;

    @Column(name = "NAME")
    @JsonProperty("name")
    private String name;

    @Column(name = "IMAGE", length = 500)
    @JsonProperty("image")
    private String image;

    @Column(name = "CURRENT_PRICE", precision = 30, scale = 10)
    @JsonProperty("current_price")
    private BigDecimal currentPrice;

    @Column(name = "MARKET_CAP", precision = 30, scale = 10)
    @JsonProperty("market_cap")
    private BigDecimal marketCap;

    @Column(name = "MARKET_CAP_RANK")
    @JsonProperty("market_cap_rank")
    private Integer marketCapRank;

    @Column(name = "FULLY_DILUTED_VALUATION", precision = 30, scale = 10)
    @JsonProperty("fully_diluted_valuation")
    private BigDecimal fullyDilutedValuation;

    @Column(name = "TOTAL_VOLUME", precision = 30, scale = 10)
    @JsonProperty("total_volume")
    private BigDecimal totalVolume;

    @Column(name = "HIGH_24H", precision = 30, scale = 10)
    @JsonProperty("high_24h")
    private BigDecimal high24h;

    @Column(name = "LOW_24H", precision = 30, scale = 10)
    @JsonProperty("low_24h")
    private BigDecimal low24h;

    @Column(name = "PRICE_CHANGE_24H", precision = 30, scale = 10)
    @JsonProperty("price_change_24h")
    private BigDecimal priceChange24h;

    @Column(name = "PRICE_CHANGE_PERCENTAGE_24H", precision = 20, scale = 10)
    @JsonProperty("price_change_percentage_24h")
    private BigDecimal priceChangePercentage24h;

    @Column(name = "MARKET_CAP_CHANGE_24H", precision = 30, scale = 10)
    @JsonProperty("market_cap_change_24h")
    private BigDecimal marketCapChange24h;

    @Column(name = "MARKET_CAP_CHANGE_PERCENTAGE_24H", precision = 20, scale = 10)
    @JsonProperty("market_cap_change_percentage_24h")
    private BigDecimal marketCapChangePercentage24h;

    @Column(name = "CIRCULATING_SUPPLY", precision = 30, scale = 10)
    @JsonProperty("circulating_supply")
    private BigDecimal circulatingSupply;

    @Column(name = "TOTAL_SUPPLY", precision = 30, scale = 10)
    @JsonProperty("total_supply")
    private BigDecimal totalSupply;

    @Column(name = "MAX_SUPPLY", precision = 30, scale = 10)
    @JsonProperty("max_supply")
    private BigDecimal maxSupply;

    @Column(name = "ATH", precision = 30, scale = 10)
    @JsonProperty("ath")
    private BigDecimal ath;

    @Column(name = "ATH_CHANGE_PERCENTAGE", precision = 20, scale = 10)
    @JsonProperty("ath_change_percentage")
    private BigDecimal athChangePercentage;

    @Column(name = "ATH_DATE")
    @JsonProperty("ath_date")
    private Instant athDate;

    @Column(name = "ATL", precision = 30, scale = 10)
    @JsonProperty("atl")
    private BigDecimal atl;

    @Column(name = "ATL_CHANGE_PERCENTAGE", precision = 20, scale = 10)
    @JsonProperty("atl_change_percentage")
    private BigDecimal atlChangePercentage;

    @Column(name = "ATL_DATE")
    @JsonProperty("atl_date")
    private Instant atlDate;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(
            name = "times",
            column = @Column(
                name = "ROI_TIMES",
                precision = 30,
                scale = 10
            )
        ),
        @AttributeOverride(
            name = "currency",
            column = @Column(name = "ROI_CURRENCY")
        ),
        @AttributeOverride(
            name = "percentage",
            column = @Column(
                name = "ROI_PERCENTAGE",
                precision = 30,
                scale = 10
            )
        )
    })
    @JsonProperty("roi")
    private RoiModel roi;

    @Column(name = "LAST_UPDATED")
    @JsonProperty("last_updated")
    private Instant lastUpdated;
}