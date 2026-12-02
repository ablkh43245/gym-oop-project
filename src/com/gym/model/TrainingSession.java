package com.gym.model;

import com.gym.exception.SessionFullException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class TrainingSession implements Identifiable, Comparable<TrainingSession> {
    private final String id;
    private String title;
    private String trainerId;
    private LocalDateTime dateTime;
    private int capacity;
    private boolean personalSession;
    private final Set<String> enrolledMemberIds = new LinkedHashSet<>();

    public TrainingSession(String id, String title, String trainerId,
                           LocalDateTime dateTime, int capacity, boolean personalSession) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Session ID cannot be blank.");
        }
        if (trainerId == null || trainerId.isBlank()) {
            throw new IllegalArgumentException("Trainer ID cannot be blank.");
        }
        if (dateTime == null) {
            throw new IllegalArgumentException("Session date/time cannot be null.");
        }
        this.id = id.trim();
        setTitle(title);
        this.trainerId = trainerId.trim();
        this.dateTime = dateTime;
        setCapacity(capacity);
        this.personalSession = personalSession;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Session title cannot be blank.");
        }
        this.title = title.trim().replace(";", "");
    }

    public String getTrainerId() {
        return trainerId;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive.");
        }
        this.capacity = capacity;
    }

    public boolean isPersonalSession() {
        return personalSession;
    }

    public Set<String> getEnrolledMemberIds() {
        return Collections.unmodifiableSet(enrolledMemberIds);
    }

    public int getEnrolledCount() {
        return enrolledMemberIds.size();
    }

    public boolean isFull() {
        return enrolledMemberIds.size() >= capacity;
    }

    public boolean isMemberEnrolled(String memberId) {
        return enrolledMemberIds.contains(memberId);
    }

    public void enroll(String memberId) throws SessionFullException {
        if (enrolledMemberIds.contains(memberId)) {
            throw new SessionFullException("Member " + memberId + " is already enrolled in " + id);
        }
        if (isFull()) {
            throw new SessionFullException("Session " + id + " (" + title + ") is full.");
        }
        enrolledMemberIds.add(memberId);
    }

    public void restoreEnrolledMember(String memberId) {
        if (memberId != null && !memberId.isBlank()) {
            enrolledMemberIds.add(memberId.trim());
        }
    }

    public String toCsvLine() {
        String membersJoined = String.join(",", enrolledMemberIds);
        return String.join(";",
                id, title, trainerId, dateTime.toString(),
                String.valueOf(capacity), String.valueOf(personalSession), membersJoined);
    }

    @Override
    public int compareTo(TrainingSession other) {
        int cmp = this.dateTime.compareTo(other.dateTime);
        return (cmp != 0) ? cmp : this.id.compareTo(other.id);
    }

    @Override
    public String toString() {
        String kind = personalSession ? "PERSONAL (VIP)" : "GROUP";
        return String.format("%s | %s [%s] | Trainer: %s | Time: %s | Spots: %d/%d",
                id, title, kind, trainerId, dateTime, enrolledMemberIds.size(), capacity);
    }
}
