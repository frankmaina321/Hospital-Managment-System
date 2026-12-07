package com.hospital.models;

public class PrescriptionItem {
    
    private int itemId;
    private int prescriptionId;
    private int medicineId;
    private String dosage;
    private String frequency;
    private String duration;
    
    //Constructor without ID
    public  PrescriptionItem(int prescriptionId, int medicineId, String dosage, String frequency, String duration) {
            
            this.prescriptionId = prescriptionId;
            this.medicineId = medicineId;
            this.dosage = dosage;
            this.frequency = frequency;
            this.duration = duration;
    }
    
    //Getters and Setters
    public int getItemId(){
        return itemId;
    }
    public void setItemId(int itemId){
        this.itemId = itemId;
    }
    
    public int getPrescriptionId() {
        return prescriptionId;
    }
    public void setPrescriptionId(int prescriptionId){
        this.prescriptionId = prescriptionId;
    }
    
    public int getMedicineId() {
        return medicineId;
    }
    public void setMedicineId(int medicineId){
        this.medicineId = medicineId;
    }
    
    public String getDosage() {
        return dosage;
    }
    public void setDosage(String dosage) {
        this.dosage = dosage;
    }
    
    public String getFrequency() {
        return frequency;
    }
    public void setFrequency(String frequency){
        this.frequency = frequency;
    }
    
    public String getDuration(){
        return duration;
    }
    public void setDuration(String duration) {
        this.duration = duration;
    }
}
