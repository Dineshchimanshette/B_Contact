package com.choudhary.contactsapp;

public class ModelCall {
    private String number;
    private String name;
    private String calltype;
    private String date;
    private String duration;

    public ModelCall(String number, String name, String calltype, String date) {
        this.number = number;
        this.name = name;
        this.calltype = calltype;
        this.date = date;
        this.duration = duration;
    }

    // Getters
    public String getNumber() { return number; }
    public String getName() { return name; }
    public String getCalltype() { return calltype; }
    public String getDate() { return date; }
    public String getDuration() { return duration; }

    // Setters
    public void setNumber(String number) { this.number = number; }
    public void setName(String name) { this.name = name; }
    public void setCalltype(String calltype) { this.calltype = calltype; }
    public void setDate(String date) { this.date = date; }
    public void setDuration(String duration) { this.duration = duration; }
}
