package com.coldchain360.dto;
import jakarta.validation.constraints.DecimalMin; import jakarta.validation.constraints.NotNull; import java.math.BigDecimal;
public class StockOperationRequest { @NotNull private Long batchId; @NotNull private Long warehouseId; private Long destinationWarehouseId; @NotNull @DecimalMin("0.01") private BigDecimal quantity; private String notes;
 public Long getBatchId(){return batchId;} public void setBatchId(Long v){batchId=v;} public Long getWarehouseId(){return warehouseId;} public void setWarehouseId(Long v){warehouseId=v;}
 public Long getDestinationWarehouseId(){return destinationWarehouseId;} public void setDestinationWarehouseId(Long v){destinationWarehouseId=v;} public BigDecimal getQuantity(){return quantity;} public void setQuantity(BigDecimal v){quantity=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;} }
