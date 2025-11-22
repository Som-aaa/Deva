package com.deva.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Hospital {
    private String name;
    private String address;
    private String phone;
    private int distanceMeters;

    @JsonCreator
    public Hospital(@JsonProperty("name") String name, 
                   @JsonProperty("address") String address, 
                   @JsonProperty("phone") String phone, 
                   @JsonProperty("distanceMeters") int distanceMeters) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.distanceMeters = distanceMeters;
    }

    public Hospital() {
        // Default constructor for Jackson
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public int getDistanceMeters() { return distanceMeters; }
    public void setDistanceMeters(int distanceMeters) { this.distanceMeters = distanceMeters; }
}
