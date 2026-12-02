package com.gym.ui;

import com.gym.exception.EntityNotFoundException;
import com.gym.exception.InvalidMembershipException;
import com.gym.exception.SessionFullException;
import com.gym.model.AnnualDiscountStrategy;
import com.gym.model.AttendanceRecord;
import com.gym.model.DiscountStrategy;
import com.gym.model.Membership;
import com.gym.model.NoDiscountStrategy;
import com.gym.model.StudentDiscountStrategy;
import com.gym.model.Trainer;
import com.gym.model.TrainingSession;
import com.gym.service.BookingService;
import com.gym.service.MembershipService;
import com.gym.service.ReportService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ConsoleMenu {
    private final InputHelper input;
    private final MembershipService membershipService;
    private final BookingService bookingService;
    private final ReportService reportService;
    private final Runnable saveAction;

    public ConsoleMenu(InputHelper input,
                       MembershipService membershipService,
                       BookingService bookingService,
                       ReportService reportService,
                       Runnable saveAction) {
        this.input = input;
        this.membershipService = membershipService;
        this.bookingService = bookingService;
        this.reportService = reportService;
        this.saveAction = saveAction;
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = input.readInt("Choose option: ", 0, 9);
            System.out.println();
            try {
                switch (choice) {
                    case 1 -> handleRegisterMembership();
                    case 2 -> handleListMemberships();
                    case 3 -> handleRenewOrDeactivate();
                    case 4 -> handleTrainers();
                    case 5 -> handleSessions();
                    case 6 -> handleBookSession();
                    case 7 -> handleCheckIn();
                    case 8 -> handleReports();
                    case 9 -> saveAction.run();
                    case 0 -> {
                        saveAction.run();
                        running = false;
                        System.out.println("Goodbye!");
                    }
                }
            } catch (EntityNotFoundException | InvalidMembershipException | SessionFullException
                     | IllegalArgumentException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
            System.out.println();
        }
    }

    private void printMainMenu() {
        System.out.println("====== GYM & FITNESS CLUB SYSTEM (A8) ======");
        System.out.println("1. Register new membership");
        System.out.println("2. View all memberships");
        System.out.println("3. Renew or deactivate membership");
        System.out.println("4. Manage trainers (add / view)");
        System.out.println("5. Manage sessions (create / view)");
        System.out.println("6. Book member into training session");
        System.out.println("7. Check-in member & view attendance");
        System.out.println("8. Analytics & Reports (Stream API)");
        System.out.println("9. Save data to CSV");
        System.out.println("0. Save & Exit");
    }

    private void handleRegisterMembership() {
        System.out.println("Types: 1) BASIC  2) PREMIUM  3) VIP");
        int typeChoice = input.readInt("Select type: ", 1, 3);
        String type = switch (typeChoice) {
            case 1 -> "BASIC";
            case 2 -> "PREMIUM";
            default -> "VIP";
        };
        String name = input.readNonEmptyString("Member full name: ");
        double basePrice = input.readDouble("Base price ($): ", 10.0, 5000.0);
        int months = input.readInt("Duration (months): ", 1, 24);

        int extraCount;
        String trainerId = "NONE";
        boolean spa = false;

        if (type.equals("BASIC")) {
            extraCount = input.readInt("Number of included visits: ", 1, 100);
        } else {
            extraCount = input.readInt("Guest passes count: ", 0, 20);
            if (type.equals("VIP")) {
                trainerId = input.readNonEmptyString("Assigned trainer ID (e.g. T-001): ");
                spa = input.readYesNo("Include SPA access?");
            }
        }

        Membership created = membershipService.registerMembership(
                type, name, basePrice, months, extraCount, trainerId, spa);
        DiscountStrategy strategy = chooseDiscountStrategy();
        System.out.println("Created: " + created);
        System.out.printf(Locale.US, "Final price with %s: $%.2f%n",
                strategy.getName(), created.calculateFinalPrice(strategy));
    }

    private void handleListMemberships() {
        int sortMode = input.readInt("Sort by: 1) End date (Comparable)  2) Name (Comparator): ", 1, 2);
        List<Membership> list = (sortMode == 1)
                ? membershipService.getAllSortedByEndDate()
                : membershipService.getAllSortedByName();
        if (list.isEmpty()) {
            System.out.println("No memberships found.");
            return;
        }
        list.forEach(System.out::println);
    }

    private void handleRenewOrDeactivate() throws EntityNotFoundException {
        String id = input.readNonEmptyString("Membership ID: ");
        int action = input.readInt("Action: 1) Renew  2) Deactivate: ", 1, 2);
        if (action == 1) {
            int months = input.readInt("Extra months: ", 1, 24);
            membershipService.renewMembership(id, months);
            System.out.println("Membership " + id + " renewed successfully.");
        } else {
            membershipService.deactivateMembership(id);
            System.out.println("Membership " + id + " deactivated.");
        }
    }

    private void handleTrainers() {
        int action = input.readInt("1) View trainers by rating  2) Add trainer: ", 1, 2);
        if (action == 1) {
            List<Trainer> trainers = bookingService.getTrainersSortedByRating();
            if (trainers.isEmpty()) {
                System.out.println("No trainers registered.");
            } else {
                trainers.forEach(System.out::println);
            }
        } else {
            String name = input.readNonEmptyString("Trainer name: ");
            String spec = input.readNonEmptyString("Specialization (e.g. Strength, Yoga, Boxing): ");
            double rating = input.readDouble("Rating (1.0 - 5.0): ", 1.0, 5.0);
            Trainer t = bookingService.addTrainer(name, spec, rating);
            System.out.println("Added trainer: " + t);
        }
    }

    private void handleSessions() throws EntityNotFoundException {
        int action = input.readInt("1) View all sessions  2) Create session: ", 1, 2);
        if (action == 1) {
            List<TrainingSession> sessions = bookingService.getAllSessionsSortedByDate();
            if (sessions.isEmpty()) {
                System.out.println("No sessions scheduled.");
            } else {
                sessions.forEach(System.out::println);
            }
        } else {
            String title = input.readNonEmptyString("Session title: ");
            String trainerId = input.readNonEmptyString("Trainer ID (e.g. T-001): ");
            LocalDateTime dt = input.readDateTime("Start date & time");
            int capacity = input.readInt("Max capacity: ", 1, 100);
            boolean personal = input.readYesNo("Is this a personal VIP session?");
            TrainingSession s = bookingService.createSession(title, trainerId, dt, capacity, personal);
            System.out.println("Created session: " + s);
        }
    }

    private void handleBookSession()
            throws EntityNotFoundException, InvalidMembershipException, SessionFullException {
        String memberId = input.readNonEmptyString("Membership ID (e.g. M-001): ");
        String sessionId = input.readNonEmptyString("Session ID (e.g. S-001): ");
        bookingService.bookSession(memberId, sessionId);
        System.out.println("Booking confirmed for " + memberId + " -> " + sessionId);
    }

    private void handleCheckIn() throws EntityNotFoundException, InvalidMembershipException {
        int action = input.readInt("1) Check-in member  2) View attendance log: ", 1, 2);
        if (action == 1) {
            String memberId = input.readNonEmptyString("Membership ID: ");
            String sessionId = input.readNonEmptyString("Session ID: ");
            AttendanceRecord record = bookingService.checkIn(memberId, sessionId);
            System.out.println("Checked in: " + record);
        } else {
            List<AttendanceRecord> log = bookingService.getAttendanceLog();
            if (log.isEmpty()) {
                System.out.println("Attendance log is empty.");
            } else {
                log.forEach(System.out::println);
            }
        }
    }

    private void handleReports() {
        System.out.println("--- Reports ---");
        System.out.println("1. Revenue by membership type & total revenue");
        System.out.println("2. Top 3 most popular sessions");
        System.out.println("3. Search available sessions by trainer specialization");
        System.out.println("4. Average trainer rating & attendance summary");
        int choice = input.readInt("Select report: ", 1, 4);

        switch (choice) {
            case 1 -> {
                DiscountStrategy strategy = chooseDiscountStrategy();
                Map<String, Double> byType = reportService.getRevenueByMembershipType(strategy);
                double total = reportService.getTotalActiveRevenue(strategy);
                System.out.println("Revenue (" + strategy.getName() + "):");
                byType.forEach((k, v) -> System.out.printf(Locale.US, "  %-10s: $%.2f%n", k, v));
                System.out.printf(Locale.US, "  TOTAL     : $%.2f%n", total);
            }
            case 2 -> {
                System.out.println("Top popular sessions:");
                reportService.getTopPopularSessions(3).forEach(System.out::println);
            }
            case 3 -> {
                String spec = input.readNonEmptyString("Enter specialization keyword: ");
                List<TrainingSession> found = reportService.findAvailableSessionsBySpecialization(spec);
                if (found.isEmpty()) {
                    System.out.println("No available sessions match: " + spec);
                } else {
                    found.forEach(System.out::println);
                }
            }
            case 4 -> {
                System.out.printf(Locale.US, "Average trainer rating: %.2f / 5.00%n",
                        reportService.getAverageTrainerRating());
                System.out.println("Attendance count per member:");
                reportService.getAttendanceCountByMember()
                        .forEach((m, count) -> System.out.println("  " + m + ": " + count + " visit(s)"));
            }
        }
    }

    private DiscountStrategy chooseDiscountStrategy() {
        System.out.println("Discount: 1) None (0%)  2) Student (15%)  3) Annual (20%)");
        int c = input.readInt("Choose discount strategy: ", 1, 3);
        return switch (c) {
            case 2 -> new StudentDiscountStrategy();
            case 3 -> new AnnualDiscountStrategy();
            default -> new NoDiscountStrategy();
        };
    }
}
