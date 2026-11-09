# CampusEase Database Setup Guide (XAMPP MySQL / MariaDB)

This directory contains the database setup SQL scripts and seed data for the **CampusEase - Simplified Campus Workflow Management System**.

---

## 📁 File Contents

| File Name | Description |
| :--- | :--- |
| **`sql/campusease_db.sql`** | Complete SQL script containing database creation (`campusease_db`), all 7 table schemas (DDL), primary/foreign key constraints, and sample seed data (DML). |

---

## 🛠️ How to Import into XAMPP MySQL

### Option 1: Via phpMyAdmin (Web UI)
1. Open XAMPP Control Panel and start **MySQL**.
2. Open your browser and navigate to `http://localhost/phpmyadmin`.
3. Click on the **Import** tab at the top menu.
4. Click **Choose File** and select `sql/campusease_db.sql` from this project folder.
5. Scroll to the bottom and click **Import**.

### Option 2: Via Command Prompt / PowerShell
1. Open Command Prompt or PowerShell.
2. Run the following command:
   ```cmd
   C:\xampp\mysql\bin\mysql.exe -u root < "c:\Campusease – Simplified Campus Workflow\sql\campusease_db.sql"
   ```

---

## 🔑 Pre-Configured Seed Users

All default accounts are pre-seeded with the password: **`password123`**

| Role | Name | Email |
| :--- | :--- | :--- |
| **System Admin** | System Admin | `admin@campusease.edu` |
| **Principal / Executive** | Dr. Robert Vance | `principal@campusease.edu` |
| **HOD (Computer Science)** | Prof. Alan Turing | `hod.cs@campusease.edu` |
| **Faculty** | Dr. Grace Hopper | `faculty.john@campusease.edu` |
| **Student** | Alex Mercer | `student.alex@campusease.edu` |
| **Supervisor** | David Miller | `supervisor.david@campusease.edu` |
| **Maintenance Staff** | Bob Taylor | `maint.bob@campusease.edu` |
| **IT Support Staff** | Sarah Jenkins | `it.sarah@campusease.edu` |

---

## 🚀 Running Spring Boot Application with MySQL Profile

To run the application using this XAMPP MySQL database:

1. Verify `src/main/resources/application-mysql.yml` matches your MySQL root password (default password in XAMPP is empty string `""` or `"rootpassword"` if configured).
2. Run the application with the `mysql` Spring profile active:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   ```
