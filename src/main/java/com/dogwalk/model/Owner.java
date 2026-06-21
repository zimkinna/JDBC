package com.dogwalk.model;

public class Owner {
    private String mail;
    private String surname;
    private String name;
    private String patronymic;
    private String phoneNumber;

    public Owner() {}

    public Owner(String mail, String surname, String name, String patronymic, String phoneNumber) {
        this.mail = mail;
        this.surname = surname;
        this.name = name;
        this.patronymic = patronymic;
        this.phoneNumber = phoneNumber;
    }

    public String getMail() { return mail; }
    public void setMail(String mail) { this.mail = mail; }
    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPatronymic() { return patronymic; }
    public void setPatronymic(String patronymic) { this.patronymic = patronymic; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getFullName() {
        return surname + " " + name + (patronymic != null && !patronymic.isEmpty() ? " " + patronymic : "");
    }

    @Override
    public String toString() {
        return String.format("Владелец{email='%s', %s, тел='%s'}", mail, getFullName(), phoneNumber);
    }
}