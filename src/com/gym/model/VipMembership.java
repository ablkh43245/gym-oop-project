package com.gym.model;

import java.time.LocalDate;

public class VipMembership extends PremiumMembership {
    private static final double VIP_EXTRA_FEE = 40.0;
    private String assignedTrainerId;
    private boolean spaAccess;

    public VipMembership(String id, String memberName, double basePrice,
                         LocalDate startDate, LocalDate endDate, boolean active,
                         int guestPasses, String assignedTrainerId, boolean spaAccess) {
        super(id, memberName, basePrice, startDate, endDate, active, guestPasses);
        setAssignedTrainerId(assignedTrainerId);
        this.spaAccess = spaAccess;
    }

    public String getAssignedTrainerId() {
        return assignedTrainerId;
    }

    public void setAssignedTrainerId(String assignedTrainerId) {
        this.assignedTrainerId = (assignedTrainerId == null || assignedTrainerId.isBlank())
                ? "NONE" : assignedTrainerId.trim().replace(";", "");
    }

    public boolean hasSpaAccess() {
        return spaAccess;
    }

    public void setSpaAccess(boolean spaAccess) {
        this.spaAccess = spaAccess;
    }

    @Override
    public double calculateFinalPrice(DiscountStrategy strategy) {
        return strategy.applyDiscount(getBasePrice() * PREMIUM_MULTIPLIER + VIP_EXTRA_FEE);
    }

    @Override
    public String getType() {
        return "VIP";
    }

    @Override
    public String getBenefits() {
        return super.getBenefits()
                + " + Personal Trainer (" + assignedTrainerId + ")"
                + (spaAccess ? " + SPA" : "");
    }

    @Override
    public boolean canBookPersonalTrainer() {
        return true;
    }

    @Override
    protected String getExtraCsvFields() {
        return super.getExtraCsvFields() + ";" + assignedTrainerId + ";" + spaAccess;
    }
}
