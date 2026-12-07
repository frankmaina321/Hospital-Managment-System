package com.hospital.models;

public class Doctor {
    
    private int doctorsId;
    private String firstName;
    private String lastName;
    private String specialization;
    private String phone;
    private String email;
    private Integer depertmentId;
    
    public Doctor() {
    }
    public Doctor( String firstName, String lastName, String specialization, String phone, String email, Integer departmentId){
        this.firstName = firstName;
        this.lastName = lastName;
        this.specialization = specialization;
        this.phone = phone;
        this.email = email;
        this.depertmentId = depertmentId;
        
                
    } 
    
    public int getDoctorsId() {
        return doctorsId;
    }
    
    public void setDoctorsId(int doctorsId) {
        this.doctorsId = doctorsId;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getSpecialization() {
        return specialization;
    }
    
    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public Integer getDepertmentId() {
        return depertmentId;
    }
    
    public void setDepertmentId(Integer depertmentId) {
        this.depertmentId = depertmentId;
    }
    
}
