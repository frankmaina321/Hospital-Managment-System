\# Hospital Management System



A desktop-based Hospital Management System developed using Java Swing, JDBC and MySQL. The application helps manage essential hospital operations through a centralized graphical interface.



\## Features



\- \*\*Patient Management:\*\* Register, view and manage patient records.

\- \*\*Doctor Management:\*\* Manage doctor information and specializations.

\- \*\*Department Management:\*\* Organize hospital departments.

\- \*\*Appointment Management:\*\* Schedule and manage patient appointments.

\- \*\*Medical Records:\*\* Store diagnoses, treatments and clinical notes.

\- \*\*Medicine Management:\*\* Manage available medicines.

\- \*\*Prescription Management:\*\* Create prescriptions and manage prescribed items.

\- \*\*Billing Management:\*\* Generate and manage patient bills.

\- \*\*Payment Management:\*\* Record and manage payments.

\- \*\*User Management:\*\* Create and manage system accounts.

\- \*\*Authentication:\*\* Secure login using password hashing.



\## Technologies Used



\- Java (JDK 21)

\- Java Swing

\- JDBC

\- MySQL

\- XAMPP

\- Maven

\- NetBeans IDE

\- Git and GitHub



\## Project Structure



```text

Hospital\_Database/

├── pom.xml

├── README.md

├── .gitignore

└── src/

&#x20;   └── main/

&#x20;       └── java/

&#x20;           └── com/

&#x20;               └── hospital/

&#x20;                   ├── Main.java

&#x20;                   ├── dao/

&#x20;                   ├── database/

&#x20;                   ├── models/

&#x20;                   └── views/

```



\## Requirements



\- JDK 21 or later

\- MySQL Server

\- NetBeans IDE or another Java IDE

\- Maven



\## Getting Started



1\. Clone this repository.

2\. Open the project in NetBeans.

3\. Create the hospital database in MySQL.

4\. Import the required database tables.

5\. Configure the database connection in `DBConnection.java`.

6\. Build the project using Maven.

7\. Run `Main.java` to launch the application.



\## Security



User passwords are hashed using PBKDF2WithHmacSHA256 with individual random salts.



Do not commit database passwords, real patient records or other confidential information.



\## Project Status



Core hospital management modules have been implemented and tested.



\## Author



Developed as a Java desktop application project.

