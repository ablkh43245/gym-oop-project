package com.gym.service;

import com.gym.exception.EntityNotFoundException;
import com.gym.exception.InvalidMembershipException;
import com.gym.exception.SessionFullException;
import com.gym.model.AttendanceRecord;
import com.gym.model.Identifiable;
import com.gym.model.Membership;
import com.gym.model.Trainer;
import com.gym.model.TrainingSession;
import com.gym.repository.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class BookingService {
    private final Repository<Membership> membershipRepo;
    private final Repository<Trainer> trainerRepo;
    private final Repository<TrainingSession> sessionRepo;
    private final List<AttendanceRecord> attendanceLog;

    public BookingService(Repository<Membership> membershipRepo,
                          Repository<Trainer> trainerRepo,
                          Repository<TrainingSession> sessionRepo,
                          List<AttendanceRecord> attendanceLog) {
        this.membershipRepo = membershipRepo;
        this.trainerRepo = trainerRepo;
        this.sessionRepo = sessionRepo;
        this.attendanceLog = attendanceLog;
    }

    public Trainer addTrainer(String name, String specialization, double rating) {
        String id = generateId("T", trainerRepo);
        Trainer trainer = new Trainer(id, name, specialization, rating);
        trainerRepo.save(trainer);
        return trainer;
    }

    public List<Trainer> getTrainersSortedByRating() {
        List<Trainer> list = trainerRepo.findAll();
        list.sort(Comparator.comparingDouble(Trainer::getRating).reversed());
        return list;
    }

    public TrainingSession createSession(String title, String trainerId,
                                         LocalDateTime dateTime, int capacity,
                                         boolean personalSession) throws EntityNotFoundException {
        if (!trainerRepo.existsById(trainerId)) {
            throw new EntityNotFoundException("Trainer not found: " + trainerId);
        }
        String id = generateId("S", sessionRepo);
        TrainingSession session = new TrainingSession(id, title, trainerId, dateTime, capacity, personalSession);
        sessionRepo.save(session);
        return session;
    }

    public List<TrainingSession> getAllSessionsSortedByDate() {
        List<TrainingSession> list = sessionRepo.findAll();
        Collections.sort(list);
        return list;
    }

    public void bookSession(String memberId, String sessionId)
            throws EntityNotFoundException, InvalidMembershipException, SessionFullException {
        Membership membership = membershipRepo.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("Membership not found: " + memberId));
        TrainingSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("Session not found: " + sessionId));

        if (!membership.isValidNow()) {
            throw new InvalidMembershipException("Membership " + memberId + " is inactive or expired.");
        }
        if (session.isPersonalSession() && !membership.canBookPersonalTrainer()) {
            throw new InvalidMembershipException(
                    "Only VIP memberships can book personal training sessions.");
        }
        session.enroll(memberId);
        sessionRepo.save(session);
    }

    public AttendanceRecord checkIn(String memberId, String sessionId)
            throws EntityNotFoundException, InvalidMembershipException {
        Membership membership = membershipRepo.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("Membership not found: " + memberId));
        TrainingSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("Session not found: " + sessionId));

        if (!session.isMemberEnrolled(memberId)) {
            throw new InvalidMembershipException(
                    "Member " + memberId + " is not booked for session " + sessionId + ".");
        }

        // Polymorphic check-in (e.g., Basic decrements visits without instanceof)
        membership.onCheckIn();
        membershipRepo.save(membership);

        String recordId = String.format("A-%03d", attendanceLog.size() + 1);
        AttendanceRecord record = new AttendanceRecord(recordId, memberId, sessionId, LocalDateTime.now());
        attendanceLog.add(record);
        return record;
    }

    public List<AttendanceRecord> getAttendanceLog() {
        return Collections.unmodifiableList(attendanceLog);
    }

    private <T extends Identifiable> String generateId(String prefix, Repository<T> repo) {
        int next = repo.findAll().size() + 1;
        String candidate = String.format("%s-%03d", prefix, next);
        while (repo.existsById(candidate)) {
            next++;
            candidate = String.format("%s-%03d", prefix, next);
        }
        return candidate;
    }
}
