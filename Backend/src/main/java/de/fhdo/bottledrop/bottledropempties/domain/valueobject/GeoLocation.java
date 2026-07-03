package de.fhdo.bottledrop.bottledropempties.domain.valueobject;

import jakarta.persistence.Embeddable;

@Embeddable
public class GeoLocation {

    private double latitude;
    private double longitude;
    private String address;

    protected GeoLocation() {
    }

    public GeoLocation(double latitude, double longitude, String address) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getAddress() {
        return address;
    }
}