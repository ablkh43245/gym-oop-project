package com.gym.model;

public class AnnualDiscountStrategy implements DiscountStrategy {
    private static final double RATE = 0.20;

    @Override
    public double applyDiscount(double amount) {
        return amount * (1.0 - RATE);
    }

    @Override
    public String getName() {
        return "Annual Discount (20%)";
    }
}
