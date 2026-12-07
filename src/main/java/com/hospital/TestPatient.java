
package com.hospital;

import com.hospital.dao.PatientDAO;
import com.hospital.models.Patient;

import java.time.LocalDate;

public class TestPatient {

    public static void main(String[] args) {

        PatientDAO dao = new PatientDAO();

        // Create a sample patient
        Patient patient = new Patient(
            "John",
            "Kamau",
            LocalDate.of(2000, 5, 15),
            "Male",
            "0712345678",
            "john@example.com",
            "Nairobi",
            "0723456789"
        );

        // Save patient to database
        boolean result = dao.addPatient(patient);

        if (result) {
            System.out.println("Patient registered successfully!");
        } else {
            System.out.println("Patient was NOT saved!");
        }

        // Display registered patients
        System.out.println("\nREGISTERED PATIENTS");

        for (Patient p : dao.getAllPatients()) {

            System.out.println(
                p.getPatientId() + " | "
                + p.getFirstName() + " "
                + p.getLastName() + " | "
                + p.getPhone()
            );
        }
    }
}

