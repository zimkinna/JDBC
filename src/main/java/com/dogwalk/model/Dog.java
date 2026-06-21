package com.dogwalk.model;

public class Dog {
    private int registrationNumber;
    private String ownerMail;
    private String breedTitle;
    private String name;
    private short age;
    private String characteristicsFeatures;
    private String medicalContraindications;

    public Dog() {}

    public Dog(int registrationNumber, String ownerMail, String breedTitle, String name,
               short age, String characteristicsFeatures, String medicalContraindications) {
        this.registrationNumber = registrationNumber;
        this.ownerMail = ownerMail;
        this.breedTitle = breedTitle;
        this.name = name;
        this.age = age;
        this.characteristicsFeatures = characteristicsFeatures;
        this.medicalContraindications = medicalContraindications;
    }

    public int getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(int registrationNumber) { this.registrationNumber = registrationNumber; }
    public String getOwnerMail() { return ownerMail; }
    public void setOwnerMail(String ownerMail) { this.ownerMail = ownerMail; }
    public String getBreedTitle() { return breedTitle; }
    public void setBreedTitle(String breedTitle) { this.breedTitle = breedTitle; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public short getAge() { return age; }
    public void setAge(short age) { this.age = age; }
    public String getCharacteristicsFeatures() { return characteristicsFeatures; }
    public void setCharacteristicsFeatures(String characteristicsFeatures) { this.characteristicsFeatures = characteristicsFeatures; }
    public String getMedicalContraindications() { return medicalContraindications; }
    public void setMedicalContraindications(String medicalContraindications) { this.medicalContraindications = medicalContraindications; }

    @Override
    public String toString() {
        return String.format("Собака{№%d, кличка='%s', возраст=%d, порода='%s', владелец='%s'}",
                registrationNumber, name, age, breedTitle, ownerMail);
    }
}