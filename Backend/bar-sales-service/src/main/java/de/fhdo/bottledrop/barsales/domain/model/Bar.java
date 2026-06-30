package de.fhdo.bottledrop.barsales.domain.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Bar {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String name;
    private String location;

    @OneToMany(mappedBy = "bar", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BarStockItem> beverageStock = new ArrayList<>();

    public Bar() {}

    public Bar(String name, String location) {
        this.name = name;
        this.location = location;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
    public List<BarStockItem> getBeverageStock() {
        return beverageStock;
    }

    public void setBeverageStock(List<BarStockItem> beverageStock) {
        this.beverageStock = beverageStock;
    }

    public void addStockItem(BarStockItem item) {
        beverageStock.add(item);
        item.setBar(this);
    }
}
