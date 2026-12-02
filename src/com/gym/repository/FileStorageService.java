package com.gym.repository;

import com.gym.model.AttendanceRecord;
import com.gym.model.Membership;
import com.gym.model.MembershipFactory;
import com.gym.model.Trainer;
import com.gym.model.TrainingSession;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class FileStorageService {
    private final Path dataDir;

    public FileStorageService(Path dataDir) {
        this.dataDir = dataDir;
    }

    public void saveAll(Repository<Membership> membershipRepo,
                        Repository<Trainer> trainerRepo,
                        Repository<TrainingSession> sessionRepo,
                        List<AttendanceRecord> attendanceLog) throws IOException {
        Files.createDirectories(dataDir);
        saveLines(dataDir.resolve("memberships.csv"),
                membershipRepo.findAll().stream().map(Membership::toCsvLine).toList());
        saveLines(dataDir.resolve("trainers.csv"),
                trainerRepo.findAll().stream().map(Trainer::toCsvLine).toList());
        saveLines(dataDir.resolve("sessions.csv"),
                sessionRepo.findAll().stream().map(TrainingSession::toCsvLine).toList());
        saveLines(dataDir.resolve("attendance.csv"),
                attendanceLog.stream().map(AttendanceRecord::toCsvLine).toList());
    }

    public void loadAll(Repository<Membership> membershipRepo,
                        Repository<Trainer> trainerRepo,
                        Repository<TrainingSession> sessionRepo,
                        List<AttendanceRecord> attendanceLog) {
        loadMemberships(dataDir.resolve("memberships.csv"), membershipRepo);
        loadTrainers(dataDir.resolve("trainers.csv"), trainerRepo);
        loadSessions(dataDir.resolve("sessions.csv"), sessionRepo);
        loadAttendance(dataDir.resolve("attendance.csv"), attendanceLog);
    }

    private void saveLines(Path file, List<String> lines) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    private void loadMemberships(Path file, Repository<Membership> repo) {
        if (!Files.exists(file)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    String[] p = line.split(";", -1);
                    String type = p[0];
                    String id = p[1];
                    String name = p[2];
                    double price = Double.parseDouble(p[3]);
                    LocalDate start = LocalDate.parse(p[4]);
                    LocalDate end = LocalDate.parse(p[5]);
                    boolean active = Boolean.parseBoolean(p[6]);
                    int extra = Integer.parseInt(p[7]);
                    String trainerId = p.length > 8 ? p[8] : "NONE";
                    boolean spa = p.length > 9 && Boolean.parseBoolean(p[9]);

                    Membership m = MembershipFactory.create(
                            type, id, name, price, start, end, active, extra, trainerId, spa);
                    repo.save(m);
                } catch (Exception e) {
                    System.err.println("[WARN] Skipped corrupt membership line: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("[WARN] Could not read memberships.csv: " + e.getMessage());
        }
    }

    private void loadTrainers(Path file, Repository<Trainer> repo) {
        if (!Files.exists(file)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    String[] p = line.split(";", -1);
                    repo.save(new Trainer(p[0], p[1], p[2], Double.parseDouble(p[3])));
                } catch (Exception e) {
                    System.err.println("[WARN] Skipped corrupt trainer line: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("[WARN] Could not read trainers.csv: " + e.getMessage());
        }
    }

    private void loadSessions(Path file, Repository<TrainingSession> repo) {
        if (!Files.exists(file)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    String[] p = line.split(";", -1);
                    TrainingSession s = new TrainingSession(
                            p[0], p[1], p[2], LocalDateTime.parse(p[3]),
                            Integer.parseInt(p[4]), Boolean.parseBoolean(p[5]));
                    if (p.length > 6 && !p[6].isBlank()) {
                        for (String memberId : p[6].split(",")) {
                            s.restoreEnrolledMember(memberId);
                        }
                    }
                    repo.save(s);
                } catch (Exception e) {
                    System.err.println("[WARN] Skipped corrupt session line: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("[WARN] Could not read sessions.csv: " + e.getMessage());
        }
    }

    private void loadAttendance(Path file, List<AttendanceRecord> log) {
        if (!Files.exists(file)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    String[] p = line.split(";", -1);
                    log.add(new AttendanceRecord(p[0], p[1], p[2], LocalDateTime.parse(p[3])));
                } catch (Exception e) {
                    System.err.println("[WARN] Skipped corrupt attendance line: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("[WARN] Could not read attendance.csv: " + e.getMessage());
        }
    }
}
