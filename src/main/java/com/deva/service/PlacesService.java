package com.deva.service;

import com.deva.model.Hospital;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PlacesService {

    public List<Hospital> findNearbyHospitals(Double lat, Double lon) {
        // Simple static list for MVP. Replace with Google Places / OSM integration in production.
        List<Hospital> out = new ArrayList<>();
        out.add(new Hospital("Apollo Hospitals", "Health City, Arilova, Visakhapatnam", "+91-0891-2727777", 0));
        out.add(new Hospital("SevenHills Hospital", "Rockdale Layout, Visakhapatnam", "+91-0891-6616666", 1200));
        out.add(new Hospital("Care Hospitals", "Ram Nagar, Visakhapatnam", "+91-0891-3066666", 2400));
        return out;
    }
}
