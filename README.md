# Hospital Management System

A desktop-based Hospital Management System developed using Java Swing, JDBC and MySQL. The application helps manage essential hospital operations through a centralized graphical interface.

## Features

- **Patient Management:** Register, view and manage patient records.
- **Doctor Management:** Manage doctor information and specializations.
- **Department Management:** Organize hospital departments.
- **Appointment Management:** Schedule and manage patient appointments.
- **Medical Records:** Store diagnoses, treatments and clinical notes.
- **Medicine Management:** Manage available medicines.
- **Prescription Management:** Create prescriptions and manage prescribed items.
- **Billing Management:** Generate and manage patient bills.
- **Payment Management:** Record and manage payments.
- **User Management:** Create and manage system accounts.
- **Authentication:** Secure login using password hashing.

## Technologies Used

- Java (JDK 21)
- Java Swing
- JDBC
- MySQL
- XAMPP
- Maven
- NetBeans IDE
- Git and GitHub

## Project Structure

```text
Hospital_Database/
├── pom.xml
├── README.md
├── .gitignore
├── hospital_database_structure.sql
└── src/
    └── main/
        └── java/
            └── com/
                └── hospital/
                    ├── Main.java
                    ├── dao/
                    ├── database/
                    ├── models/
                    └── views/
```

## Requirements

- JDK 21 or later
- MySQL Server
- NetBeans IDE or another Java IDE
- Maven

## Getting Started

1. Clone this repository.
2. Open the project in NetBeans.
3. Create a MySQL database named `hospital database`.
4. Import the database structure from `hospital_database_structure.sql`.
5. Configure the database environment variables:
   - `HOSPITAL_DB_URL`
   - `HOSPITAL_DB_USER`
   - `HOSPITAL_DB_PASSWORD`
6. Build the project using Maven.
7. Run `com.hospital.Main` to launch the application.

The database user should have only the permissions required by the application.

## Security

- User passwords are hashed using PBKDF2WithHmacSHA256 with individual random salts.
- Database credentials are supplied through environment variables.
- Local configuration files and sensitive information should not be committed.
- Never commit real patient records, passwords, or other confidential information.

## Project Status

Core hospital management modules have been implemented and tested in a local development environment.

This project is intended for educational and development purposes. It has not been independently audited or approved for use with real hospital patient data.

## Author

Developed as a Java desktop application project.