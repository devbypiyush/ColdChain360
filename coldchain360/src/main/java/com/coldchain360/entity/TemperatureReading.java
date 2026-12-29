package com.coldchain360.entity;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDateTime;
@Entity @Table(name="temperature_readings")
public class TemperatureReading {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,precision=6,scale=2) private BigDecimal temperatureCelsius;
 @Column(nullable=false) private LocalDateTime recordedAt;
 @Column(length=120) private String sensorCode;
 @Column(length=500) private String notes;
 @Column(nullable=false) private boolean withinRange;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="warehouse_id",nullable=false) private Warehouse warehouse;
 @PrePersist void onCreate(){if(recordedAt==null)recordedAt=LocalDateTime.now();}
 public Long getId(){return id;} public BigDecimal getTemperatureCelsius(){return temperatureCelsius;} public void setTemperatureCelsius(BigDecimal v){temperatureCelsius=v;}
 public LocalDateTime getRecordedAt(){return recordedAt;} public void setRecordedAt(LocalDateTime v){recordedAt=v;} public String getSensorCode(){return sensorCode;} public void setSensorCode(String v){sensorCode=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;} public boolean isWithinRange(){return withinRange;} public void setWithinRange(boolean v){withinRange=v;}
 public Warehouse getWarehouse(){return warehouse;} public void setWarehouse(Warehouse v){warehouse=v;}
}
