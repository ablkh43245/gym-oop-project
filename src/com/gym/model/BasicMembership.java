package com.gym.model;

import com.gym.exception.InvalidMembershipException;
import java.time.LocalDate;

public class BasicMembership extends Membership {
    private int remainingVisits;

    public BasicMembership(String id, String memberName, double basePrice,
                           LocalDate startDate, LocalDate endDate, boolean active,
                           int remainingVisits) {
        super(id, memberName, basePrice, startDate, endDate, active);
        setRemainingVisits(remainingVisits);
    }

    public int getRemainingVisits() {
        return remainingVisits;
    }

    public void setRemainingVisits(int remainingVisits) {
        if (remainingVisits < 0) {
            throw new IllegalArgumentException("Remaining visits cannot be negative.");
        }
        this.remainingVisits = remainingVisits;
    }

    @Override
    public void onCheckIn() throws InvalidMembershipException {
        super.onCheckIn();
        if (remainingVisits <= 0) {
            throw new InvalidMembershipException(
                    "Basic membership " + getId() + " has no remaining visits.");
        }
        remainingVisits--;
    }

    @Override
    public double calculateFinalPrice(DiscountStrategy strategy) {
        return strategy.applyDiscount(getBasePrice());
    }

    @Override
    public String getType() {
        return "BASIC";
    }

    @Override
    public String getBenefits() {
        return "Gym + Group classes (visits left: " + remainingVisits + ")";
    }

    @Override
    public boolean canBookPersonalTrainer() {
        return false;
    }

    @Override
    protected String getExtraCsvFields() {
        return String.valueOf(remainingVisits);
    }
}
