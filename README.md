# Five-a-Side Football Pitch Booking System

Software Engineering (901341) - Stage 3: Implementation and Testing
Al al-Bayt University - Team DB - Section S2 - Idea 10

## About the project

A small web system to book a five-a-side football pitch by the hour.
The player logs in, sees the free hours of each pitch, books one hour, and can modify or cancel his booking.
The admin manages the pitches and sees a bookings report.

| Req. | What it does |
|------|--------------|
| FR-1 | Login with roles (Admin / Player) |
| FR-2 | Browse and search pitches and free hours (by date and type) |
| FR-3 | Book a pitch for one hour |
| FR-4 | Modify or cancel a booking (before its time) |
| FR-5 | Admin: add / edit / delete pitches and see the bookings report |

## Technologies (3-Tier)

- Tier 1 (UI): JSP pages, HTML, CSS
- Tier 2 (Logic): Java Servlets + service classes
- Tier 3 (Data): MySQL (XAMPP) with JDBC
- Tests: JUnit 4
- Build: Maven

## Folders

```
README.md
pom.xml
database/schema.sql      the 4 tables (Users, Pitches, Time_Slots, Bookings) + test data
src/model/               User, Pitch, TimeSlot, Booking
src/db/                  DBConnection (Tier 3)
src/dao/                 the SQL for each table (Tier 3)
src/service/             the rules: AuthService, PitchService, BookingService, AdminService (Tier 2)
src/servlet/             LoginServlet, PitchServlet, BookingServlet, AdminServlet (Tier 2)
web/WEB-INF/pages/       the JSP pages UI-1 to UI-5 (Tier 1)
tests/                   unit tests TC-01 to TC-05
```

## How to run (Windows)

What you need: JDK 17, XAMPP and Apache NetBeans (NetBeans has Maven inside it).

1. Open XAMPP and press Start on Apache and MySQL.
2. Go to http://localhost/phpmyadmin then Import, choose `database/schema.sql` and press Go.
   This makes the database `pitch_booking` with the 4 tables and test data.
3. In NetBeans: File > Open Project and choose this folder.
4. Run the tests: right click on the project > Test.
5. Run the website: right click on the project > Run Maven > Goals, write `jetty:run` and press OK.
   Wait until you see `Started Server`, then open http://localhost:8080

If MySQL has a password on your PC, change it in `src/db/DBConnection.java`.

Or from the command line (if Maven is installed): `mvn test` and `mvn jetty:run`

## Test accounts

| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | Admin |
| ali | ali123 | Player |
| omar | omar123 | Player |
| ahmad | ahmad123 | Player |

## Test cases

| ID | Req. | What we test |
|----|------|--------------|
| TC-01 | FR-1 | correct login (Player / Admin), wrong password, empty fields |
| TC-02 | FR-2 | search all / by type, booked hours are gray, no days in the past |
| TC-03 | FR-3 | book a free hour, same hour twice is blocked, past time, maintenance pitch |
| TC-04 | FR-4 | modify to a free hour, modify to a booked hour, cancel, cancel someone else's booking |
| TC-05 | FR-5 | add / edit / delete pitch, wrong price, player can't do admin actions, report |

The tests use fake DAO classes (data in memory), so they don't need MySQL.

## Team DB

| Name | ID | Stage 3 work |
|------|----|--------------|
| Ali Mohammad Sabri Abu Halateem (Leader) | 2300901051 | coordination, booking CRUD (FR-3, FR-4), GitHub and Moodle |
| Adham Rabee Ahmad Al-Omari | 2200901229 | database (schema.sql), DAO classes, admin CRUD (FR-5) |
| Yaseen Zaid Yaseen Al-Mahadeen | 2300901142 | test cases and unit tests (TC-01 to TC-05) |
| Aseed Jamil Mohammad Hijazi | 2350901004 | login and search pages (FR-1, FR-2), README |
