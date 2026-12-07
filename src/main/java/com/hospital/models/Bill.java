package com.hospital.models;

import java.math.BigDecimal;
import java.sql.Timestamp;
	
public class Bill {
    private int billId;
    private int patientId;
    private BigDecimal totalAmount;
    private String status;
    private Timestamp billDate;
    
    //Constructor without ID
    public Bill(int patientId, BigDecimal totalAmount, String status) {
	this.patientId = patientId;
	this.totalAmount = totalAmount;
	this.status = status;
    }
    
    //GETTERS AND SETTERS
    
    public int getBillId() {
	return billId;
    }
    public void setBillId(int billId){
	this.billId = billId;
    }
    
    public int getPatientId(){
	return patientId;
    }
    public void setPatientId(int patientId){
	this.patientId = patientId;
    }
    
    public BigDecimal getTotalAmount(){
	return totalAmount;
    }
    public void setTotalAmount(BigDecimal totalAmount){
	this.totalAmount = totalAmount;
    }
    
    public String getStatus(){
	return status;
    }
    public void setStatus(String status){
	this.status = status;
    }
    
    public Timestamp getBillDate(){
	return billDate;
    }
    public void setBillDate(Timestamp billDate){
	this.billDate = billDate;
    }
    
}
