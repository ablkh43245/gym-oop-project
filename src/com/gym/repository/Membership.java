package com.gym.model;

import com.gym.exception.InvalidMembershipException;
import java.time.LocalDate;
import java.util.Locale;

public abstract class Membership implements Identifiable, Billable, Comparable<Membership> {
    private final String id;
    private String memberName;
    private double basePrice;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean active;

    protected Membership(String id, String memberName, double basePrice,
                         LocalDate startDate, LocalDate endDate, boolean active) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Membership ID cannot be blank.");
        }
        this.id = id.trim();
        setMemberName(memberName);
        setBasePrice(basePrice);
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Invalid membership date range.");
        }
        this.startDate = startDate;
        this.endDate = endDate;
        this.active = active;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        if (memberName == null || memberName.isBlank()) {
            throw new IllegalArgumentException("Member name cannot be blank.");
        }
        this.memberName = memberName.trim().replace(";", "");
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        if (basePrice <= 0) {
            throw new IllegalArgumentException("Base price must be positive.");
        }
        this.basePrice = basePrice;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isValidNow() {
        return active && !LocalDate.now().isAfter(endDate);
    }

    public void renew(int extraMonths) {
        if (extraMonths <= 0) {
            throw new IllegalArgumentException("Renewal months must be positive.");
        }
        LocalDate baseDate = endDate.isAfter(LocalDate.now()) ? endDate : LocalDate.now();
        this.endDate = baseDate.plusMonths(extraMonths);
        this.active = true;
    }

    public void onCheckIn() throws InvalidMembershipException {
        if (!isValidNow()) {
            throw new InvalidMembershipException(
                    "Membership " + id + " is inactive or expired (" + endDate + ").");
        }
    }

    public abstract String getType();
    public abstract String getBenefits();
    public abstract boolean canBookPersonalTrainer();
    protected abstract String getExtraCsvFields();

    public String toCsvLine() {
        return String.format(Locale.US, "%s;%s;%s;%.2f;%s;%s;%b;%s",
                getType(), id, memberName, basePrice, startDate, endDate, active, getExtraCsvFields());
    }

    @Override
    public int compareTo(Membership other) {
        int cmp = this.endDate.compareTo(other.endDate);
        return (cmp != 0) ? cmp : this.id.compareTo(other.id);
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "[%s] %s | %s | Base: $%.2f | Valid: %s..%s | Active: %s | %s",
                getType(), id, memberName, basePrice, startDate, endDate, active, getBenefits());
    }
}

