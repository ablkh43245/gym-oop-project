package com.gym.model;

import java.time.LocalDate;

public final class MembershipFactory {
    private MembershipFactory() {
    }

    public static Membership create(String type, String id, String memberName,
                                    double basePrice, LocalDate startDate, LocalDate endDate,
                                    boolean active, int extraCount,
                                    String trainerId, boolean spaAccess) {
        if (type == null) {
            throw new IllegalArgumentException("Membership type cannot be null.");
        }
        return switch (type.trim().toUpperCase()) {
            case "BASIC" -> new BasicMembership(
                    id, memberName, basePrice, startDate, endDate, active, extraCount);
            case "PREMIUM" -> new PremiumMembership(
                    id, memberName, basePrice, startDate, endDate, active, extraCount);
            case "VIP" -> new VipMembership(
                    id, memberName, basePrice, startDate, endDate, active, extraCount, trainerId, spaAccess);
            default -> throw new IllegalArgumentException("Unknown membership type: " + type);
        };
    }
}
