package com.hospital.models;

public class Depertment {

    private int depertmentId;
    private String depertmentName;
    private String description;

    public Depertment(int depertmentId, String depertmentName,
                      String description) {
        this.depertmentId = depertmentId;
        this.depertmentName = depertmentName;
        this.description = description;
    }

    public Depertment(String depertmentName, String description) {
        this.depertmentName = depertmentName;
        this.description = description;
    }

    public int getDepertmentId() {
        return depertmentId;
    }

    public void setDepertmentId(int depertmentId) {
        this.depertmentId = depertmentId;
    }

    public String getDepertmentName() {
        return depertmentName;
    }

    public void setDepertmentName(String depertmentName) {
        this.depertmentName = depertmentName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

