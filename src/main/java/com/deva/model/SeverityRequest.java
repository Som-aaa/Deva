package com.deva.model;

public class SeverityRequest {
    private int rating;
    private Double geoLat;
    private Double geoLon;
    private Integer age;
    private String symptom; // Store the symptom for remedy generation

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public Double getGeoLat() { return geoLat; }
    public void setGeoLat(Double geoLat) { this.geoLat = geoLat; }
    public Double getGeoLon() { return geoLon; }
    public void setGeoLon(Double geoLon) { this.geoLon = geoLon; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getSymptom() { return symptom; }
    public void setSymptom(String symptom) { this.symptom = symptom; }
}
