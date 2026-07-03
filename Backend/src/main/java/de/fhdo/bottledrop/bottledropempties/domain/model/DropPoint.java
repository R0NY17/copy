package de.fhdo.bottledrop.bottledropempties.domain.model;

import de.fhdo.bottledrop.bottledropempties.domain.valueobject.Capacity;
import de.fhdo.bottledrop.bottledropempties.domain.valueobject.GeoLocation;
import jakarta.persistence.*;

@Entity
public class DropPoint {

    @Id
    private String dropPointId;

    private String name;

    @Embedded
    private GeoLocation location;

    @Embedded
    private Capacity capacity;

    protected DropPoint() {
    }

    public DropPoint(String dropPointId, String name, GeoLocation location, Capacity capacity) {
        this.dropPointId = dropPointId;
        this.name = name;
        this.location = location;
        this.capacity = capacity;
    }

    public boolean hasAvailableCapacity() {
        return capacity.hasAvailableCapacity();
    }

    public void increaseLoad(int amount) {
        this.capacity = capacity.increaseLoad(amount);
    }

    public void decreaseLoad(int amount) {
        this.capacity = capacity.decreaseLoad(amount);
    }

    public String getDropPointId() {
        return dropPointId;
    }

    public String getName() {
        return name;
    }

    public GeoLocation getLocation() {
        return location;
    }

    public Capacity getCapacity() {
        return capacity;
    }
}