package de.fhdo.bottledrop.empties.domain.model;

import de.fhdo.bottledrop.empties.domain.valueobject.Capacity;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class DropPoint {

    @Id
    private String dropPointId;

    private String name;

    private String address;

    @Embedded
    private Capacity capacity;

    protected DropPoint() {
    }

    public DropPoint(
            String dropPointId,
            String name,
            String address,
            Capacity capacity
    ) {
        this.dropPointId = dropPointId;
        this.name = name;
        this.address = address;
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

    public String getAddress() {
        return address;
    }

    public Capacity getCapacity() {
        return capacity;
    }
}