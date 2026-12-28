package com.moneyinpolitics.webofpolitics.repository.impl;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.neo4j.driver.Value;
import org.neo4j.driver.types.Node;

/** Small value-mapping helpers shared by the Neo4j repositories. */
final class Neo4jSupport {

    private Neo4jSupport() {}

    static String text(Value value) {
        return value == null || value.isNull() ? null : value.asString();
    }

    static Long longValue(Value value) {
        return value == null || value.isNull() ? null : value.asLong();
    }

    static BigDecimal decimalValue(Value value) {
        return value == null || value.isNull() ? null : BigDecimal.valueOf(value.asDouble());
    }

    static LocalDate dateValue(Value value) {
        return value == null || value.isNull() ? null : value.asLocalDate();
    }

    static String nodeText(Node node, String key) {
        Value v = node.get(key);
        return v.isNull() ? null : v.asString();
    }
}