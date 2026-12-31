<div align="center">

<img src="src/main/resources/static/images/logo.png" alt="CampusEase Logo" width="110" />

# 🎓 CampusEase — Simplified Campus Workflow

**A full-stack Spring Boot campus workflow & approval automation platform with role-based access, SHA-256 signed audit trails, conflict-aware facility booking, IT helpdesk, maintenance tracking, and executive analytics.**

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.5-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-RBAC-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-SSR_UI-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![H2](https://img.shields.io/badge/H2-In--Memory_Mode-004088?style=for-the-badge)

[Overview](#-overview) • [Key Features](#-key-features) • [Workflows](#-approval--service-workflows) • [Roles & Demo Accounts](#-roles--demo-accounts) • [Database](#-database-schema) • [Getting Started](#-getting-started) • [Routes](#-routes-overview)

</div>

---

## 📖 Overview

**CampusEase** replaces fragmented spreadsheets, paper forms, and email chains with a centralized, auditable workflow engine built for educational institutions. It connects **students, faculty, HODs, the principal, supervisors, maintenance teams, IT support staff, and administrators** through a single role-aware portal.

Every approval, assignment, rejection, and completion is automatically recorded with a **SHA-256 digital signature stamp** (`DIG-SIG-<16-HEX>`), triggers targeted **in-app notifications**, and updates linked records (such as facility bookings and asset maintenance history) inside database transactions.

---

## ✨ Key Features

- 🔐 **Role-Based Access Control (8 Roles)** — Powered by Spring Security 6 with BCrypt password hashing and custom `UserDetailsService`, tailors dashboards, visible queues, and restricted routes (such as `/analytics/**` for `ROLE_PRINCIPAL` & `ROLE_ADMIN`).
- 🔄 **Multi-Tier Approval Engine** — Automatically routes requests (`EVT-`, `BKG-`, `MNT-`, `IT-`) through dynamic approval chains based on request type and requester role, with deadline tracking and priority levels (`LOW`, `MEDIUM`, `HIGH`, `URGENT`).
- 🔏 **SHA-256 Digital Signature Audit Trail** — Every workflow action logs actor, role, previous/next status, timestamp, comments, and a tamper-evident hash stamp (`DIG-SIG-...`) to `approval_workflow_logs`.
- 🏛️ **Conflict-Aware Facility Booking** — Browse campus auditoriums, seminar halls, labs, classrooms, and conference rooms. Prevents double-booking across overlapping time slots (including pending bookings) and keeps booking status synced with its approval request.
- 🛠️ **Maintenance & Asset History Tracking** — Supervisors dispatch maintenance staff; resolving a ticket records resolution notes and actual repair cost directly into `asset_maintenance_history`.
- 💻 **IT Helpdesk Ticketing** — Dedicated `/ithelpdesk` portal for submitting and resolving campus IT/network incidents with real-time assignment updates.
- 🔔 **In-App Notification Center** — Automatically alerts requesters on status changes and notifies the next approver or support role when action is needed, with single and bulk mark-as-read support.
- 📊 **Principal / Executive Analytics** — Tracks total, pending, completed, and delayed requests, total maintenance cost, room usage count, status/type breakdowns, and department-wise costs via both a dashboard view and JSON endpoint (`/analytics/api/data`).
- ⚡ **Zero-Friction Dual Database Mode** — Run immediately with **in-memory H2** (`-Dspring-boot.run.profiles=h2`) or connect to **MySQL 8 / MariaDB** using the included `sql/campusease_db.sql` script.

---

## 🔀 Approval & Service Workflows

```mermaid
flowchart LR
    subgraph Event["🎉 Event Request (EVT-)"]
        E1["Student"] --> E2["PENDING_FACULTY"]
        E2 -->|Approve| E3["PENDING_HOD"]
        E3 -->|Approve| E4["PENDING_PRINCIPAL"]
        E4 -->|Approve| E5["APPROVED"]
    end

    subgraph Booking["🏛️ Facility Booking (BKG-)"]
        B1["Requester\n(overlap check)"] --> B2["PENDING_HOD"]
        B2 -->|Approve| B3["PENDING_PRINCIPAL"]
        B3 -->|Approve| B4["APPROVED\n(slot confirmed)"]
    end

    subgraph Ops["🛠️ Maintenance (MNT-) & 💻 IT Support (IT-)"]
        O1["Requester"] --> O2["PENDING_ASSIGNMENT"]
        O2 -->|Assign Staff| O3["IN_PROGRESS"]
        O3 -->|Complete + Cost| O4["COMPLETED\n(+ Asset History)"]
    end
```

> Any approver can also **REJECT** a request with comments, updating the status to `REJECTED` (and syncing any linked facility booking) while logging a signed audit entry.

### Lifecycle Statuses

| Status | Meaning |
| :--- | :--- |
| `PENDING_FACULTY` | Awaiting Faculty review (student event requests) |
| `PENDING_HOD` | Awaiting Head of Department approval |
| `PENDING_PRINCIPAL` | Awaiting Principal / Executive final approval |
| `PENDING_ASSIGNMENT` | Awaiting Supervisor (Maintenance) or IT Staff dispatch |
| `IN_PROGRESS` | Assigned to staff and actively being resolved |
| `APPROVED` | Approved through all required tiers |
| `COMPLETED` | Resolved with notes and optional actual cost logged |
| `REJECTED` | Declined with reviewer comments |
| `CANCELLED` | Cancelled request |

---

## 👥 Roles & Demo Accounts

On first startup against an empty database, **`DataInitializer`** automatically seeds 8 demo accounts, 5 campus facilities, and sample workflows (Event, Maintenance, IT Support).

All pre-seeded demo accounts use the password: **`password123`**

| Role | Spring Authority | Name | Email |
| :--- | :--- | :--- | :--- |
| **System Administrator** | `ROLE_ADMIN` | System Admin | `admin@campusease.edu` |
| **Principal / Executive** | `ROLE_PRINCIPAL` | Dr. Robert Vance (Principal) | `principal@campusease.edu` |
| **Head of Department** | `ROLE_HOD` | Prof. Alan Turing (HOD) | `hod.cs@campusease.edu` |
| **Faculty** | `ROLE_FACULTY` | Dr. Grace Hopper | `faculty.john@campusease.edu` |
| **Student** | `ROLE_STUDENT` | Alex Mercer | `student.alex@campusease.edu` |
| **Supervisor** | `ROLE_SUPERVISOR` | David Miller (Supervisor) | `supervisor.david@campusease.edu` |
| **Maintenance Staff** | `ROLE_MAINTENANCE_STAFF` | Bob Taylor (Maintenance) | `maint.bob@campusease.edu` |
| **IT Support Staff** | `ROLE_IT_STAFF` | Sarah Jenkins (IT) | `it.sarah@campusease.edu` |

### Pre-Seeded Campus Facilities

| Facility | Category | Capacity | Location |
| :--- | :--- | :---: | :--- |
| Grand Central Auditorium | Auditorium | 500 | Block A, Ground Floor |
| Seminar Hall Alpha | Seminar Hall | 150 | Block B, 2nd Floor |
| Advanced Computing Lab 302 | Lab | 60 | Block C, 3rd Floor |
| Interactive Classroom 101 | Classroom | 80 | Block A, 1st Floor |
| Executive Boardroom | Conference Room | 30 | Admin Block, 4th Floor |

---

## 🗄️ Database Schema

Seven relational tables defined via JPA entities and exported in [`sql/campusease_db.sql`](sql/campusease_db.sql):

| Table | Purpose |
| :--- | :--- |
| `users` | Accounts, BCrypt passwords, roles, departments, and contact numbers |
| `facilities` | Campus venues with category, capacity, location, amenities, and cover image |
| `campus_requests` | Unified workflow requests (`EVT-`, `BKG-`, `MNT-`, `IT-`), priority, deadlines, costs, and status |
| `approval_workflow_logs` | Immutable audit history with actor, transition, comments, and `DIG-SIG-...` SHA-256 hash |
| `facility_bookings` | Time-slot reservations linked to `facilities` and `campus_requests` |
| `asset_maintenance_history` | Permanent repair ledger capturing asset category, technician, resolution notes, and actual cost |
| `notifications` | User-targeted alerts with read state and deep link to the relevant request |

---

## 🛠️ Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend** | Java 17, Spring Boot 3.2.5, Spring MVC, Spring Validation, Spring Mail |
| **Security** | Spring Security 6, BCrypt Password Encoder, Role-Based Access Control (RBAC) |
| **Data / ORM** | Spring Data JPA, Hibernate |
| **Databases** | MySQL 8 / MariaDB (default profile) & H2 in-memory (`h2` profile with `/h2-console`) |
| **Frontend** | Thymeleaf (with Spring Security 6 extras), HTML5, CSS3, Vanilla JavaScript |
| **Build & Test** | Apache Maven, JUnit 5, Spring Boot Test, Spring Security Test |

---

## 🚀 Getting Started

### Prerequisites

- **Java 17** or higher
- **Maven 3.8+**
- *(Optional)* **MySQL 8.0 / MariaDB** (e.g., via XAMPP) — not required if using the `h2` profile!

### 1. Clone the repository

```bash
git clone https://github.com/satyananda-123/Campusease-Simplified-Campus-Workflow.git
cd Campusease-Simplified-Campus-Workflow
```

### 2A. Quick Run — In-Memory H2 (No DB Setup Needed)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

- App URL: **http://localhost:8080**
- H2 Console: **http://localhost:8080/h2-console** (JDBC URL: `jdbc:h2:mem:campuseasedb`, user: `sa`, password: `password`)

### 2B. Run with MySQL / MariaDB (XAMPP)

1. Start **MySQL** in XAMPP.
2. *(Optional)* Import [`sql/campusease_db.sql`](sql/campusease_db.sql) via phpMyAdmin or CLI — see [`sql/README.md`](sql/README.md) for step-by-step instructions. Otherwise Hibernate (`ddl-auto: update`) auto-creates `campusease_db` and `DataInitializer` seeds the demo data on first launch.
3. Verify `src/main/resources/application.yml` / `application-mysql.yml` credentials match your MySQL setup (default: `root` with empty password).
4. Start the app:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

Open **http://localhost:8080** and sign in with any of the demo accounts above.

### 3. Run the test suite

```bash
mvn test
```

> `CampusEaseApplicationTests` runs under the `h2` profile and verifies facility availability checking, pending-slot overlap blocking, HOD → Principal multi-tier approval, and automatic booking status synchronization.

---

## 🌐 Routes Overview

| Area | Method & Path | Access | Description |
| :--- | :--- | :--- | :--- |
| **Auth** | `GET /login`, `GET/POST /register`, `POST /logout` | Public | Sign-in, registration & session management |
| **Dashboard** | `GET /`, `GET /dashboard` | Authenticated | Role-tailored overview (Executive view for Principal/Admin) |
| **Requests** | `GET /requests`, `GET/POST /requests/create`, `GET /requests/{id}`, `POST /requests/action` | Authenticated | Unified request queue, submission, detail view, approve/reject/assign/complete actions |
| **Facilities** | `GET /facilities`, `GET /facilities/book/{id}`, `POST /facilities/book` | Authenticated | Venue catalog & conflict-aware time-slot booking |
| **IT Helpdesk** | `GET /ithelpdesk`, `GET/POST /ithelpdesk/create` | Authenticated | IT ticket queue & submission form |
| **Maintenance** | `GET/POST /maintenance/report`, `GET /maintenance/history` | Authenticated | Fault reporting & asset repair cost history |
| **Notifications** | `GET /notifications`, `POST /notifications/{id}/read`, `POST /notifications/read-all` | Authenticated | Alert center with single & bulk mark-as-read |
| **Analytics** | `GET /analytics`, `GET /analytics/api/data` | `PRINCIPAL`, `ADMIN` | Executive KPI dashboard & JSON metrics API |

---

## 📁 Project Structure

```text
Campusease-Simplified-Campus-Workflow/
├── pom.xml                                  # Maven dependencies & Spring Boot 3.2.5 build
├── sql/
│   ├── campusease_db.sql                    # Complete MySQL schema (7 tables) & seed data
│   └── README.md                            # XAMPP MySQL import guide
└── src/
    ├── main/
    │   ├── java/com/campusease/
    │   │   ├── CampusEaseApplication.java   # Entry point
    │   │   ├── config/                      # SecurityConfig & DataInitializer
    │   │   ├── controller/                  # 8 MVC & analytics controllers
    │   │   ├── dto/                         # Request, action, registration & analytics DTOs
    │   │   ├── model/                       # 7 JPA entities + 5 workflow enums
    │   │   ├── repository/                  # Spring Data JPA repositories
    │   │   ├── security/                    # CustomUserDetailsService
    │   │   └── service/                     # Workflow engine, facilities, analytics, notifications
    │   └── resources/
    │       ├── application.yml              # Default config (MySQL)
    │       ├── application-mysql.yml        # Explicit MySQL profile
    │       ├── application-h2.yml           # Zero-setup H2 in-memory profile
    │       ├── static/                      # CSS, JS, and CampusEase logo
    │       └── templates/                   # Thymeleaf views (auth, dashboard, requests, etc.)
    └── test/java/com/campusease/
        └── CampusEaseApplicationTests.java  # Workflow & overlap-check integration test
```

---

## 👨‍💻 Author

**Satyananda Sahoo** — [@satyananda-123](https://github.com/satyananda-123)

<div align="center">

⭐ *If you found CampusEase useful or inspiring, consider giving this repository a star!*

</div>
