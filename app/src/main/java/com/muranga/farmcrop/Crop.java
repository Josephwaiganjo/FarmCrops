package com.muranga.farmcrop;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class Crop {
    private long id;
    private String name;
    private String plotName;
    private String plantingDate;   // format: dd/MM/yyyy
    private String harvestDate;    // format: dd/MM/yyyy
    private String area;

    public static final String DATE_FORMAT = "dd/MM/yyyy";

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPlotName() { return plotName; }
    public void setPlotName(String plotName) { this.plotName = plotName; }

    public String getPlantingDate() { return plantingDate; }
    public void setPlantingDate(String plantingDate) { this.plantingDate = plantingDate; }

    public String getHarvestDate() { return harvestDate; }
    public void setHarvestDate(String harvestDate) { this.harvestDate = harvestDate; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    /** Days remaining until harvest. Negative means overdue. */
    public long getDaysToHarvest() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        try {
            Date harvest = sdf.parse(harvestDate);
            Date today = sdf.parse(sdf.format(new Date())); // strip time component
            long diff = harvest.getTime() - today.getTime();
            return TimeUnit.MILLISECONDS.toDays(diff);
        } catch (ParseException e) {
            return Long.MIN_VALUE;
        }
    }

    public String getStatusText() {
        long days = getDaysToHarvest();
        if (days == Long.MIN_VALUE) return "Unknown";
        if (days < 0) return "Overdue by " + Math.abs(days) + " day(s)";
        if (days == 0) return "Harvest today!";
        return days + " day(s) to harvest";
    }
}