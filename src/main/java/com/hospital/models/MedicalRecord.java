
package com.hospital.models;

import java.sql.Timestamp;

public class MedicalRecord {

    private int recordId;
    private int patientId;
    private int doctorsId;
    private Integer appointmentId;
    private String diagnosis;
    private String treatment;
    private String notes;
    private Timestamp recordDate;

    // Empty constructor
    public MedicalRecord() {
    }

    // Constructor for creating a medical record
    public MedicalRecord(
            int patientId,
            int doctorsId,
            Integer appointmentId,
            String diagnosis,
            String treatment,
            String notes) {

        this.patientId = patientId;
        this.doctorsId = doctorsId;
        this.appointmentId = appointmentId;
        this.diagnosis = diagnosis;
        this.treatment = treatment;
        this.notes = notes;
    }

    // Full constructor
    public MedicalRecord(
            int recordId,
            int patientId,
            int doctorsId,
            Integer appointmentId,
            String diagnosis,
            String treatment,
            String notes,
            Timestamp recordDate) {

        this.recordId = recordId;
        this.patientId = patientId;
        this.doctorsId = doctorsId;
        this.appointmentId = appointmentId;
        this.diagnosis = diagnosis;
        this.treatment = treatment;
        this.notes = notes;
        this.recordDate = recordDate;
    }

    public int getRecordId() {
        return recordId;
    }

    public void setRecordId(int recordId) {
        this.recordId = recordId;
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

    public Integer getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Integer appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getTreatment() {
        return treatment;
    }

    public void setTreatment(String treatment) {
        this.treatment = treatment;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Timestamp getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(Timestamp recordDate) {
        this.recordDate = recordDate;
    }
}
