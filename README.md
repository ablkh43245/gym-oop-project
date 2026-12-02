# Gym & Fitness Club Membership System (Topic A8)

End-of-term Java OOP console application for managing fitness club memberships, trainers, group and personal training sessions, attendance logs, and analytical reports.

## Team (3 Members)
* **Abylaikhan (Core OOP & UML):** `com.gym.model`, `com.gym.exception`, UML class diagram
* **Tamirlan (Storage & Analytics):** `com.gym.repository`, `ReportService`, `README.md`
* **Zhannur (Services & Console UI):** `MembershipService`, `BookingService`, `com.gym.ui`, demo

---

## Key Features
* **3-Level Membership Hierarchy:** `Membership` (abstract) → `PremiumMembership` → `VipMembership`, plus `BasicMembership` with visit limits.
* **Polymorphic Pricing & Strategy Pattern:** Dynamic discount calculation via `DiscountStrategy` (`NoDiscountStrategy`, `StudentDiscountStrategy` 15%, `AnnualDiscountStrategy` 20%).
* **Factory Pattern:** Centralized membership creation and CSV deserialization in `MembershipFactory`.
* **Session Booking & Check-In:** Prevents duplicate bookings with `Set<String>`, restricts personal sessions to VIP members, and automatically decrements visits on `BasicMembership` check-in without `instanceof`.
* **CSV Persistence:** Automatic and manual save/load via `java.nio.file.Path` and `Files` (`./data/*.csv`) with graceful handling of missing or corrupted lines.
* **Stream API Analytics:** 6 stream pipelines (`filter`, `map`, `sorted`, `collect`, `reduce`, `groupingBy`, `average`) for revenue breakdowns, top popular sessions, trainer search, and attendance statistics.

---

## Project Structure

```text
gym-oop-project/
├── docs/
│   ├── uml.png                 # UML Class Diagram
│   ├── screen-menu.png         # Main menu & membership list screenshot
│   └── screen-report.png       # Stream API reports screenshot
├── src/com/gym/
│   ├── exception/              # EntityNotFoundException, SessionFullException, InvalidMembershipException
│   ├── model/                  # Membership hierarchy, Trainer, TrainingSession, AttendanceRecord, Strategies, Factory
│   ├── repository/             # Generic Repository<T>, InMemoryRepository<T>, FileStorageService
│   ├── service/                # MembershipService, BookingService, ReportService
│   └── ui/                     # InputHelper, ConsoleMenu, Main
├── .gitignore
└── README.md