package de.fhdo.bottledrop.bottledropempties.domain.valueobject;

import jakarta.persistence.Embeddable;

@Embeddable
public class Capacity {

    private int maximum;
    private int currentLoad;

    protected Capacity() {
    }

    public Capacity(int maximum, int currentLoad) {
        if (maximum <= 0) {
            throw new IllegalArgumentException("Maximum capacity must be greater than zero");
        }
        if (currentLoad < 0 || currentLoad > maximum) {
            throw new IllegalArgumentException("Current load must be between 0 and maximum capacity");
        }

        this.maximum = maximum;
        this.currentLoad = currentLoad;
    }

    public boolean hasAvailableCapacity() {
        return currentLoad < maximum;
    }

    public int available() {
        return maximum - currentLoad;
    }

    public Capacity increaseLoad(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (currentLoad + amount > maximum) {
            throw new IllegalStateException("Bottle drop point capacity exceeded");
        }

        return new Capacity(maximum, currentLoad + amount);
    }

    public Capacity decreaseLoad(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (currentLoad - amount < 0) {
            throw new IllegalStateException("Current load cannot become negative");
        }

        return new Capacity(maximum, currentLoad - amount);
    }

    public int getMaximum() {
        return maximum;
    }

    public int getCurrentLoad() {
        return currentLoad;
    }
}