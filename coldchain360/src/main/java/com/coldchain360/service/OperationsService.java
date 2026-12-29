package com.coldchain360.service;

import com.coldchain360.dto.StockOperationRequest;
import com.coldchain360.dto.TemperatureRequest;
import com.coldchain360.entity.*;
import com.coldchain360.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class OperationsService {
 private final InventoryRepository inventoryRepo; private final BatchRepository batchRepo; private final WarehouseRepository warehouseRepo;
 private final StockMovementRepository movementRepo; private final TemperatureReadingRepository temperatureRepo;
 @Value("${coldchain.temperature.min-celsius:-25}") private BigDecimal minTemperature;
 @Value("${coldchain.temperature.max-celsius:8}") private BigDecimal maxTemperature;
 public OperationsService(InventoryRepository i,BatchRepository b,WarehouseRepository w,StockMovementRepository m,TemperatureReadingRepository t){inventoryRepo=i;batchRepo=b;warehouseRepo=w;movementRepo=m;temperatureRepo=t;}
 private Batch batch(Long id){return batchRepo.findById(id).orElseThrow(()->new IllegalArgumentException("Batch not found: "+id));}
 private Warehouse warehouse(Long id){return warehouseRepo.findById(id).orElseThrow(()->new IllegalArgumentException("Warehouse not found: "+id));}
 private Inventory inventory(Warehouse w,Batch b){return inventoryRepo.findByWarehouseIdAndBatchId(w.getId(),b.getId()).stream().findFirst().orElseGet(()->{Inventory x=new Inventory();x.setWarehouse(w);x.setBatch(b);x.setAvailableQuantity(BigDecimal.ZERO);x.setReservedQuantity(BigDecimal.ZERO);x.setReorderLevel(BigDecimal.ZERO);return x;});}
 private void movement(String type,BigDecimal q,String notes,Batch b,Warehouse from,Warehouse to){StockMovement m=new StockMovement();m.setMovementType(type);m.setQuantity(q);m.setNotes(notes);m.setBatch(b);m.setSourceWarehouse(from);m.setDestinationWarehouse(to);movementRepo.save(m);}
 @Transactional public Inventory receive(StockOperationRequest r){Batch b=batch(r.getBatchId());Warehouse w=warehouse(r.getWarehouseId());Inventory i=inventory(w,b);i.setAvailableQuantity(i.getAvailableQuantity().add(r.getQuantity()));Inventory saved=inventoryRepo.save(i);movement("RECEIVE",r.getQuantity(),r.getNotes(),b,null,w);return saved;}
 @Transactional public Inventory reserve(StockOperationRequest r){Batch b=batch(r.getBatchId());Warehouse w=warehouse(r.getWarehouseId());Inventory i=inventory(w,b);if(i.getAvailableQuantity().compareTo(r.getQuantity())<0)throw new IllegalArgumentException("Insufficient available stock");i.setAvailableQuantity(i.getAvailableQuantity().subtract(r.getQuantity()));i.setReservedQuantity(i.getReservedQuantity().add(r.getQuantity()));Inventory saved=inventoryRepo.save(i);movement("RESERVE",r.getQuantity(),r.getNotes(),b,w,w);return saved;}
 @Transactional public Inventory release(StockOperationRequest r){Batch b=batch(r.getBatchId());Warehouse w=warehouse(r.getWarehouseId());Inventory i=inventory(w,b);if(i.getReservedQuantity().compareTo(r.getQuantity())<0)throw new IllegalArgumentException("Insufficient reserved stock");i.setReservedQuantity(i.getReservedQuantity().subtract(r.getQuantity()));i.setAvailableQuantity(i.getAvailableQuantity().add(r.getQuantity()));Inventory saved=inventoryRepo.save(i);movement("RELEASE",r.getQuantity(),r.getNotes(),b,w,w);return saved;}
 @Transactional public Inventory dispatch(StockOperationRequest r){Batch b=batch(r.getBatchId());Warehouse w=warehouse(r.getWarehouseId());Inventory i=inventory(w,b);if(i.getReservedQuantity().compareTo(r.getQuantity())<0)throw new IllegalArgumentException("Dispatch quantity exceeds reserved stock");i.setReservedQuantity(i.getReservedQuantity().subtract(r.getQuantity()));Inventory saved=inventoryRepo.save(i);movement("DISPATCH",r.getQuantity(),r.getNotes(),b,w,null);return saved;}
 @Transactional public Inventory transfer(StockOperationRequest r){if(r.getDestinationWarehouseId()==null||r.getWarehouseId().equals(r.getDestinationWarehouseId()))throw new IllegalArgumentException("A different destination warehouse is required");Batch b=batch(r.getBatchId());Warehouse from=warehouse(r.getWarehouseId()),to=warehouse(r.getDestinationWarehouseId());Inventory source=inventory(from,b);if(source.getAvailableQuantity().compareTo(r.getQuantity())<0)throw new IllegalArgumentException("Insufficient available stock for transfer");source.setAvailableQuantity(source.getAvailableQuantity().subtract(r.getQuantity()));inventoryRepo.save(source);Inventory dest=inventory(to,b);dest.setAvailableQuantity(dest.getAvailableQuantity().add(r.getQuantity()));Inventory saved=inventoryRepo.save(dest);movement("TRANSFER",r.getQuantity(),r.getNotes(),b,from,to);return saved;}
 @Transactional(readOnly=true) public List<StockMovement> movements(){return movementRepo.findTop100ByOrderByCreatedAtDesc();}
 @Transactional public TemperatureReading recordTemperature(TemperatureRequest r){Warehouse w=warehouse(r.getWarehouseId());TemperatureReading t=new TemperatureReading();t.setWarehouse(w);t.setTemperatureCelsius(r.getTemperatureCelsius());t.setSensorCode(r.getSensorCode());t.setNotes(r.getNotes());t.setWithinRange(r.getTemperatureCelsius().compareTo(minTemperature)>=0&&r.getTemperatureCelsius().compareTo(maxTemperature)<=0);return temperatureRepo.save(t);}
 @Transactional(readOnly=true) public List<TemperatureReading> temperatures(){return temperatureRepo.findTop100ByOrderByRecordedAtDesc();}
 @Transactional(readOnly=true) public List<TemperatureReading> temperatureAlerts(){return temperatureRepo.findByWithinRangeFalseOrderByRecordedAtDesc();}
}
