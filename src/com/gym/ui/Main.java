package com.gym.ui;

import com.gym.model.AttendanceRecord;
import com.gym.model.BasicMembership;
import com.gym.model.Membership;
import com.gym.model.PremiumMembership;
import com.gym.model.Trainer;
import com.gym.model.TrainingSession;
import com.gym.model.VipMembership;
import com.gym.repository.FileStorageService;
import com.gym.repository.InMemoryRepository;
import com.gym.repository.Repository;
import com.gym.service.BookingService;
import com.gym.service.MembershipService;
import com.gym.service.ReportService;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Repository<Membership> membershipRepo = new InMemoryRepository<>();
        Repository<Trainer> trainerRepo = new InMemoryRepository<>();
        Repository<TrainingSession> sessionRepo = new InMemoryRepository<>();
        List<AttendanceRecord> attendanceLog = new ArrayList<>();

        FileStorageService storage = new FileStorageService(Path.of("data"));
        storage.loadAll(membershipRepo, trainerRepo, sessionRepo, attendanceLog);

        if (membershipRepo.findAll().isEmpty() && trainerRepo.findAll().isEmpty()) {
            seedDemoData(membershipRepo, trainerRepo, sessionRepo, attendanceLog);
            System.out.println("[INFO] Initialized demo data for first run.");
        }

        MembershipService membershipService = new MembershipService(membershipRepo);
        BookingService bookingService = new BookingService(
                membershipRepo, trainerRepo, sessionRepo, attendanceLog);
        ReportService reportService = new ReportService(
                membershipRepo, trainerRepo, sessionRepo, attendanceLog);

        Runnable saveAction = () -> {
            try {
                storage.saveAll(membershipRepo, trainerRepo, sessionRepo, attendanceLog);
                System.out.println("[INFO] Data saved to ./data/*.csv");
            } catch (IOException e) {
                System.err.println("[ERROR] Failed to save data: " + e.getMessage());
            }
        };

        try (Scanner scanner = new Scanner(System.in)) {
            InputHelper inputHelper = new InputHelper(scanner);
            ConsoleMenu menu = new ConsoleMenu(
                    inputHelper, membershipService, bookingService, reportService, saveAction);
            menu.start();
        }
    }

    private static void seedDemoData(Repository<Membership> membershipRepo,
                                     Repository<Trainer> trainerRepo,
                                     Repository<TrainingSession> sessionRepo,
                                     List<AttendanceRecord> attendanceLog) {
        LocalDate today = LocalDate.now();
        trainerRepo.save(new Trainer("T-001", "Alexey Smirnov", "Strength", 4.9));
        trainerRepo.save(new Trainer("T-002", "Aigerim Nurlan", "Yoga", 4.7));
        trainerRepo.save(new Trainer("T-003", "Timur Kassymov", "Boxing", 4.8));

        membershipRepo.save(new BasicMembership(
                "M-001", "Daniyar Alimov", 50.0, today.minusDays(5), today.plusMonths(1), true, 8));
        membershipRepo.save(new PremiumMembership(
                "M-002", "Madina Serik", 70.0, today.minusDays(10), today.plusMonths(3), true, 3));
        membershipRepo.save(new VipMembership(
                "M-003", "Arman Bekov", 100.0, today.minusDays(2), today.plusMonths(6), true, 5, "T-001", true));

        TrainingSession s1 = new TrainingSession(
                "S-001", "Upper Body Hypertrophy", "T-001",
                LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0),
                10, false);
        s1.restoreEnrolledMember("M-001");
        s1.restoreEnrolledMember("M-002");

        TrainingSession s2 = new TrainingSession(
                "S-002", "Morning Mobility & Yoga", "T-002",
                LocalDateTime.now().plusDays(1).withHour(12).withMinute(0).withSecond(0).withNano(0),
                15, false);
        s2.restoreEnrolledMember("M-002");

        TrainingSession s3 = new TrainingSession(
                "S-003", "1-on-1 Strength Coaching", "T-001",
                LocalDateTime.now().plusDays(2).withHour(11).withMinute(0).withSecond(0).withNano(0),
                1, true);
        s3.restoreEnrolledMember("M-003");

        sessionRepo.save(s1);
        sessionRepo.save(s2);
        sessionRepo.save(s3);

        attendanceLog.add(new AttendanceRecord("A-001", "M-001", "S-001", LocalDateTime.now().minusDays(1)));
        attendanceLog.add(new AttendanceRecord("A-002", "M-003", "S-003", LocalDateTime.now().minusHours(5)));
    }
}
