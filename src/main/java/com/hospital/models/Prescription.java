
package com.hospital.models;

import java.time.LocalDate;

public class Prescription {

    private int prescriptionId;
    private int patientId;
    private int doctorsId;
    private LocalDate prescriptionDate;

    public Prescription(int patientId, int doctorsId,
                        LocalDate prescriptionDate) {

        this.patientId = patientId;
        this.doctorsId = doctorsId;
        this.prescriptionDate = prescriptionDate;
    }

    public int getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(int prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public int getDoctorsId() {
        return doctorsId;
    }

    public void setDoctorsId(int doctorsId) {
        this.doctorsId = doctorsId;
    }

    public LocalDate getPrescriptionDate() {
        return prescriptionDate;
    }

    public void setPrescriptionDate(LocalDate prescriptionDate) {
        this.prescriptionDate = prescriptionDate;
    }
}
