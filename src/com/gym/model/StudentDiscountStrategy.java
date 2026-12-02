package com.gym.model;

public class StudentDiscountStrategy implements DiscountStrategy {
    private static final double RATE = 0.15;

    @Override
    public double applyDiscount(double amount) {
        return amount * (1.0 - RATE);
    }

    @Override
    public String getName() {
        return "Student Discount (15%)";
    }
}
