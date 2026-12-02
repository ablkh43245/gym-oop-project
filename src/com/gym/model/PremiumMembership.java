package com.gym.model;

import java.time.LocalDate;

public class PremiumMembership extends Membership {
    protected static final double PREMIUM_MULTIPLIER = 1.30;
    private int guestPasses;

    public PremiumMembership(String id, String memberName, double basePrice,
                             LocalDate startDate, LocalDate endDate, boolean active,
                             int guestPasses) {
        super(id, memberName, basePrice, startDate, endDate, active);
        setGuestPasses(guestPasses);
    }

    public int getGuestPasses() {
        return guestPasses;
    }

    public void setGuestPasses(int guestPasses) {
        if (guestPasses < 0) {
            throw new IllegalArgumentException("Guest passes cannot be negative.");
        }
        this.guestPasses = guestPasses;
    }

    @Override
    public double calculateFinalPrice(DiscountStrategy strategy) {
        return strategy.applyDiscount(getBasePrice() * PREMIUM_MULTIPLIER);
    }

    @Override
    public String getType() {
        return "PREMIUM";
    }

    @Override
    public String getBenefits() {
        return "Unlimited gym + Group classes + Guest passes: " + guestPasses;
    }

    @Override
    public boolean canBookPersonalTrainer() {
        return false;
    }

    @Override
    protected String getExtraCsvFields() {
        return String.valueOf(guestPasses);
    }
}
