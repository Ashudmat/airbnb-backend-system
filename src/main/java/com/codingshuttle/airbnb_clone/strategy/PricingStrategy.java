package com.codingshuttle.airbnb_clone.strategy;

import com.codingshuttle.airbnb_clone.entities.Inventory;

import java.math.BigDecimal;

public interface PricingStrategy {
    BigDecimal calculatePrice(Inventory inventory);
}
