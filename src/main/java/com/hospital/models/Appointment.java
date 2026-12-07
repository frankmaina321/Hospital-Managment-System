
package com.hospital.models;

import java.sql.Timestamp;

public class Appointment {

    private int appointmentId;
    private int patientId;
    private int doctorsId;
    private Timestamp appointmentDate;
    private String reason;
    private String status;

    // EMPTY CONSTRUCTOR
    public Appointment() {
    }

    // CONSTRUCTOR WITHOUT APPOINTMENT ID
    public Appointment(
            int patientId,
            int doctorsId,
            Timestamp appointmentDate,
            String reason,
            String status) {

        this.patientId = patientId;
        this.doctorsId = doctorsId;
        this.appointmentDate = appointmentDate;
        this.reason = reason;
        this.status = status;
    }

    // CONSTRUCTOR WITH APPOINTMENT ID
    public Appointment(
            int appointmentId,
            int patientId,
            int doctorsId,
            Timestamp appointmentDate,
            String reason,
            String status) {

        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorsId = doctorsId;
        this.appointmentDate = appointmentDate;
        this.reason = reason;
        this.status = status;
    }

    // GETTERS AND SETTERS

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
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

    public Timestamp getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(Timestamp appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
