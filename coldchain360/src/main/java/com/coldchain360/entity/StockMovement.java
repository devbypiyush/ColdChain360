package com.coldchain360.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name="stock_movements")
public class StockMovement {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=24) private String movementType;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal quantity;
 @Column(length=500) private String notes;
 @Column(nullable=false) private LocalDateTime createdAt;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="batch_id",nullable=false) private Batch batch;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="source_warehouse_id") private Warehouse sourceWarehouse;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="destination_warehouse_id") private Warehouse destinationWarehouse;
 @PrePersist void onCreate(){createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public String getMovementType(){return movementType;} public void setMovementType(String v){movementType=v;}
 public BigDecimal getQuantity(){return quantity;} public void setQuantity(BigDecimal v){quantity=v;} public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public Batch getBatch(){return batch;} public void setBatch(Batch v){batch=v;}
 public Warehouse getSourceWarehouse(){return sourceWarehouse;} public void setSourceWarehouse(Warehouse v){sourceWarehouse=v;}
 public Warehouse getDestinationWarehouse(){return destinationWarehouse;} public void setDestinationWarehouse(Warehouse v){destinationWarehouse=v;}
}
