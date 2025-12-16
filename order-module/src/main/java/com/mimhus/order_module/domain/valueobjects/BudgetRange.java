package com.mimhus.order_module.domain.valueobjects;

import lombok.Getter;

@Getter
public class BudgetRange {
    private final Money max;
    private final Money min;

    private BudgetRange (Money min, Money max) {
        if (min.isGreaterThan(max)) {
            throw new IllegalArgumentException("Min budget cannot greater than Max budget");
        }
        this.min = min;
        this.max = max;
    }


    public static BudgetRange of (Money min, Money max) {
        return new BudgetRange(min, max);
    }

    public boolean isWithinRange (Money amount) {
        return !amount.isLessThan(min) && !amount.isGreaterThan(max);
    }
}
