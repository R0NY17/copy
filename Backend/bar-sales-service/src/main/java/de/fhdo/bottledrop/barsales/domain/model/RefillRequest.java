package de.fhdo.bottledrop.barsales.domain.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class RefillRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String barId;
    private String beverageTypeId;
    private int requestedQuantity;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime processedAt;
    public RefillRequest() {}
    public RefillRequest(String barId, String beverageTypeId, int requestedQuantity) {
        this.barId = barId;
        this.beverageTypeId = beverageTypeId != null ? beverageTypeId.trim() : null;
        this.requestedQuantity = requestedQuantity;
        this.status = "CREATED";
        this.createdAt = LocalDateTime.now();
    }
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
    public String getBarId() {
        return barId;
    }

    public void setBarId(String barId) {
        this.barId = barId;
    }
    public String getBeverageTypeId() {
        return beverageTypeId;
    }

    public void setBeverageTypeId(String beverageTypeId) {
        this.beverageTypeId = beverageTypeId != null ? beverageTypeId.trim() : null;
    }
    public int getRequestedQuantity() {
        return requestedQuantity;
    }

    public void setRequestedQuantity(int requestedQuantity) {
        this.requestedQuantity = requestedQuantity;
    }
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }
}
