package com.dogwalk.model;

public class Breed {
    private String title;
    private String size;
    private String woolLength;

    public Breed() {}

    public Breed(String title, String size, String woolLength) {
        this.title = title;
        this.size = size;
        this.woolLength = woolLength;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    public String getWoolLength() { return woolLength; }
    public void setWoolLength(String woolLength) { this.woolLength = woolLength; }

    @Override
    public String toString() {
        return String.format("Порода{'%s', размер=%s, шерсть=%s}", title, size, woolLength);
    }
}