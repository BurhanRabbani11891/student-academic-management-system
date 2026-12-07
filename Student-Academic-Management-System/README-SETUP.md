# Student Academic Management System — current development package

## Included in this package
- Original Spring Boot web application and static StudentHub frontend.
- MariaDB/JDBC configuration for the new `student_academic_db` database.
- Database schema for users, students, batches, semesters 1–8, courses, enrollments, attendance, assessments, marks, grading, results, and fees.
- Session-based Spring Security login with BCrypt password hashes.
- Admin account bootstrap through `INITIAL_ADMIN_PASSWORD`.
- Admin-protected student listing endpoint and `/api/auth/me` identity endpoint.

## Important status
This is a **development/testing baseline**, not a finished or production-deployable academic management system. Student account provisioning, full CRUD for academic modules, student-only record scoping, official grading-scale data, curriculum course imports, CSRF-aware frontend forms, and production database hosting still need to be completed and tested. The original old `studata` database is not used by this configuration and is not modified by the schema script.

## Requirements
- JDK 21
- XAMPP MySQL/MariaDB running locally
- Windows PowerShell

## 1. Create the database
In phpMyAdmin, select Import and import:
`src/main/resources/database/schema.sql`

The script creates `student_academic_db` and eight semester rows. It does not drop or modify `studata`.

## 2. Configure local database access
Default local settings are MariaDB at `localhost:3306`, username `root`, blank password. If your MariaDB root account has a password, set `DB_PASSWORD` before starting.

## 3. Run on Windows
Open PowerShell in this folder:

```powershell
$env:INITIAL_ADMIN_PASSWORD = Read-Host "Choose a strong initial Admin password"
.\mvnw.cmd spring-boot:run
```

Open `http://localhost:8080`. Spring Security displays its login form. Sign in with username `admin` and the password entered above. The Admin is inserted only if an `admin` user does not already exist.

After first startup, stop the app with Ctrl+C and clear the one-time environment variable:

```powershell
Remove-Item Env:INITIAL_ADMIN_PASSWORD
.\mvnw.cmd spring-boot:run
```

To inspect the signed-in account, visit `http://localhost:8080/api/auth/me`.

## 4. Deploying
Do not deploy using XAMPP on your personal computer as the production database. Provision a managed MariaDB/MySQL database and set `DB_URL`, `DB_USER`, `DB_PASSWORD`, and `PORT` in the hosting provider's environment settings. Set `INITIAL_ADMIN_PASSWORD` only for the first deployment that creates the Admin, then remove it. The database must be reachable from the hosting service.

## 5. Academic policy data
No grading boundaries or course list have been invented. Add your university's official grading scale and confirmed 8-semester curriculum before relying on SGPA/CGPA calculations or course registration.
