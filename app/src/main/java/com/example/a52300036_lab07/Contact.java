package com.example.a52300036_lab07;

public class Contact {
    public long id;
    public String firstName, lastName, phone;

    public Contact(long id, String firstName, String lastName, String phone) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
    }

    public String getDisplayName() {
        return ((firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName)).trim();
    }
}