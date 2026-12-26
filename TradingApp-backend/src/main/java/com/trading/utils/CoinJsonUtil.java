package com.trading.utils;

import java.math.BigDecimal;
import java.time.Instant;

import com.fasterxml.jackson.databind.JsonNode;

public class CoinJsonUtil {

    // Get String value
    public static String getText(JsonNode node, String field) {

        JsonNode value = node.path(field);

        if (value.isMissingNode() || value.isNull()) {
            return null;
        }

        return value.asText();
    }

    // Get BigDecimal value
    public static BigDecimal getDecimal(JsonNode node, String field) {

        JsonNode value = node.path(field);

        if (value.isMissingNode() || value.isNull() || !value.isNumber()) {
            return null;
        }

        return value.decimalValue();
    }

    // Get INR currency value
    public static BigDecimal getCurrencyDecimal(JsonNode node, String field) {

        JsonNode value = node.path(field).path("inr");

        if (value.isMissingNode() || value.isNull() || !value.isNumber()) {
            return null;
        }

        return value.decimalValue();
    }

    // Get Integer value
    public static Integer getInteger(JsonNode node, String field) {

        JsonNode value = node.path(field);

        if (value.isMissingNode() || value.isNull() || !value.isNumber()) {
            return null;
        }

        return value.intValue();
    }

    // Get Instant value	
    public static Instant getInstant(JsonNode node, String field) {

        JsonNode value = node.path(field);

        if (value.isMissingNode() || value.isNull() || value.asText().isBlank()) {
            return null;
        }

        return Instant.parse(value.asText());
    }
}