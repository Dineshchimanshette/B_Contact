package com.choudhary.contactsapp;

public class Model {

    String Name , Number;

    public Model(String name, String number) {
        Name = name;
        Number = number;
    }


    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public String getNumber() {
        return Number;
    }

    public void setNumber(String number) {
        Number = number;
    }
}
