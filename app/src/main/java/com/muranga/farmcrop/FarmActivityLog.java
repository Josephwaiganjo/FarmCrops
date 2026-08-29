package com.muranga.farmcrop;

public class FarmActivityLog {
    private long id;
    private long cropId;
    private String activityType;
    private String date;
    private String notes;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getCropId() { return cropId; }
    public void setCropId(long cropId) { this.cropId = cropId; }

    public String getActivityType() { return activityType; }
    public void setActivityType(String activityType) { this.activityType = activityType; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}