# Event Management System - Setup & Instructions

A complete desktop-based Event Management System built with Java AWT, JDBC, and MySQL.

## Features
- **Admin Authentication**: Login screen validating credentials via PreparedStatement.
- **Admin Dashboard**: Single-frame UI with sidebar navigation and dynamic panel transitions.
- **Event CRUD**: Full control to create, view, edit, and delete events.
- **User Registration**: Register users to events with validation (email, phone), automatic email confirmations, and options like Veg/Non-Veg/Vegan/Others.
- **Email Broadcast**: Broadcast text notices to all users registered for an event in a separate background thread.
- **Reminder Service**: Periodic background checker that queries upcoming events starting in 1 day and sends reminder emails.

---

## Getting Started

### 1. MySQL Setup
Import/execute the `schema.sql` script to create the database and seed the default admin account:
```bash
mysql -u root -p < schema.sql
```
- **Default Username**: `admin`
- **Default Password**: `admin123`

*To update your database connection details (host, username, password), edit the constants at the top of `DBConnection.java`.*

### 2. Dependencies
All libraries are placed in the `lib/` directory:
- `mysql-connector-j-8.0.33.jar` (MySQL Driver)
- `javax.mail-1.6.2.jar` (JavaMail Client API)
- `activation-1.1.1.jar` (Java Activation Library)

### 3. Compilation
Compile all classes from this directory into the `bin` folder:
```bash
javac -d bin -cp ".;lib/mysql-connector-j-8.0.33.jar;lib/javax.mail-1.6.2.jar;lib/activation-1.1.1.jar" *.java
```

### 4. Running the Application
Launch the system using:
```bash
java -cp "bin;.;lib/mysql-connector-j-8.0.33.jar;lib/javax.mail-1.6.2.jar;lib/activation-1.1.1.jar" LoginUI
```

---

## Email Service Settings
By default, the email service operates in a **mock/simulation mode** that logs the body and recipients of the emails to the console. To hook it up to a real mail server:
1. Open `EmailService.java`.
2. Locate `private static final boolean ENABLE_REAL_EMAIL = false;` and switch it to `true`.
3. Provide your sender email address and App Password (e.g. Gmail App Password).
4. Recompile and run!
