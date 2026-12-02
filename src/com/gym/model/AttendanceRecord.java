package com.gym.model;

import java.time.LocalDateTime;

public class AttendanceRecord implements Identifiable {
    private final String id;
    private final String memberId;
    private final String sessionId;
    private final LocalDateTime checkInTime;

    public AttendanceRecord(String id, String memberId, String sessionId, LocalDateTime checkInTime) {
        if (id == null || id.isBlank() || memberId == null || memberId.isBlank()
                || sessionId == null || sessionId.isBlank() || checkInTime == null) {
            throw new IllegalArgumentException("Attendance record fields cannot be empty.");
        }
        this.id = id.trim();
        this.memberId = memberId.trim();
        this.sessionId = sessionId.trim();
        this.checkInTime = checkInTime;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public String toCsvLine() {
        return String.join(";", id, memberId, sessionId, checkInTime.toString());
    }

    @Override
    public String toString() {
        return String.format("%s | Member: %s | Session: %s | Check-in: %s",
                id, memberId, sessionId, checkInTime);
    }
}
