package com.dogwalk.model;

import java.time.LocalDate;

public class Upload {
    private int uploadId;
    private int recordNumber;
    private String routeTrack;
    private String textDescription;
    private String releaseStatus;
    private String dogName;
    private String ownerName;
    private LocalDate applicationDate;

    public Upload() {}

    public Upload(int uploadId, int recordNumber, String routeTrack, String textDescription, String releaseStatus) {
        this.uploadId = uploadId;
        this.recordNumber = recordNumber;
        this.routeTrack = routeTrack;
        this.textDescription = textDescription;
        this.releaseStatus = releaseStatus;
    }

    public int getUploadId() { return uploadId; }
    public void setUploadId(int uploadId) { this.uploadId = uploadId; }
    public int getRecordNumber() { return recordNumber; }
    public void setRecordNumber(int recordNumber) { this.recordNumber = recordNumber; }
    public String getRouteTrack() { return routeTrack; }
    public void setRouteTrack(String routeTrack) { this.routeTrack = routeTrack; }
    public String getTextDescription() { return textDescription; }
    public void setTextDescription(String textDescription) { this.textDescription = textDescription; }
    public String getReleaseStatus() { return releaseStatus; }
    public void setReleaseStatus(String releaseStatus) { this.releaseStatus = releaseStatus; }
    public String getDogName() { return dogName; }
    public void setDogName(String dogName) { this.dogName = dogName; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }

    @Override
    public String toString() {
        return String.format("Отчёт{id=%d, заявка=%d, статус='%s'}", uploadId, recordNumber, releaseStatus);
    }
}