package com.coldchain360.dto;
import jakarta.validation.constraints.NotNull; import java.math.BigDecimal;
public class TemperatureRequest { @NotNull private Long warehouseId; @NotNull private BigDecimal temperatureCelsius; private String sensorCode; private String notes;
 public Long getWarehouseId(){return warehouseId;} public void setWarehouseId(Long v){warehouseId=v;} public BigDecimal getTemperatureCelsius(){return temperatureCelsius;} public void setTemperatureCelsius(BigDecimal v){temperatureCelsius=v;}
 public String getSensorCode(){return sensorCode;} public void setSensorCode(String v){sensorCode=v;} public String getNotes(){return notes;} public void setNotes(String v){notes=v;} }
