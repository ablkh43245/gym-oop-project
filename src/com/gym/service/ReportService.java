package com.gym.service;

import com.gym.model.AttendanceRecord;
import com.gym.model.DiscountStrategy;
import com.gym.model.Membership;
import com.gym.model.Trainer;
import com.gym.model.TrainingSession;
import com.gym.repository.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ReportService {
    private final Repository<Membership> membershipRepo;
    private final Repository<Trainer> trainerRepo;
    private final Repository<TrainingSession> sessionRepo;
    private final List<AttendanceRecord> attendanceLog;

    public ReportService(Repository<Membership> membershipRepo,
                         Repository<Trainer> trainerRepo,
                         Repository<TrainingSession> sessionRepo,
                         List<AttendanceRecord> attendanceLog) {
        this.membershipRepo = membershipRepo;
        this.trainerRepo = trainerRepo;
        this.sessionRepo = sessionRepo;
        this.attendanceLog = attendanceLog;
    }


    public Map<String, Double> getRevenueByMembershipType(DiscountStrategy strategy) {
        return membershipRepo.findAll().stream()
                .filter(Membership::isActive)
                .collect(Collectors.groupingBy(
                        Membership::getType,
                        Collectors.summingDouble(m -> m.calculateFinalPrice(strategy))
                ));
    }


    public double getTotalActiveRevenue(DiscountStrategy strategy) {
        return membershipRepo.findAll().stream()
                .filter(Membership::isActive)
                .map(m -> m.calculateFinalPrice(strategy))
                .reduce(0.0, Double::sum);
    }


    public List<TrainingSession> getTopPopularSessions(int limit) {
        return sessionRepo.findAll().stream()
                .sorted(Comparator.comparingInt(TrainingSession::getEnrolledCount).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }


    public List<TrainingSession> findAvailableSessionsBySpecialization(String specialization) {
        String query = specialization.trim().toLowerCase();
        Set<String> matchingTrainerIds = trainerRepo.findAll().stream()
                .filter(t -> t.getSpecialization().toLowerCase().contains(query))
                .map(Trainer::getId)
                .collect(Collectors.toSet());

        return sessionRepo.findAll().stream()
                .filter(s -> !s.isFull() && matchingTrainerIds.contains(s.getTrainerId()))
                .sorted()
                .collect(Collectors.toList());
    }


    public double getAverageTrainerRating() {
        return trainerRepo.findAll().stream()
                .mapToDouble(Trainer::getRating)
                .average()
                .orElse(0.0);
    }


    public Map<String, Long> getAttendanceCountByMember() {
        return attendanceLog.stream()
                .collect(Collectors.groupingBy(AttendanceRecord::getMemberId, Collectors.counting()));
    }
}
