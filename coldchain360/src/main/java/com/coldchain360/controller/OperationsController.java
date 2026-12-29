package com.coldchain360.controller;
import com.coldchain360.dto.*; import com.coldchain360.entity.*; import com.coldchain360.service.OperationsService;
import jakarta.validation.Valid; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/operations") @CrossOrigin(origins="${app.cors.allowed-origins:http://localhost:5173}")
public class OperationsController { private final OperationsService service; public OperationsController(OperationsService s){service=s;}
 @PostMapping("/receive") public Inventory receive(@Valid @RequestBody StockOperationRequest r){return service.receive(r);}
 @PostMapping("/reserve") public Inventory reserve(@Valid @RequestBody StockOperationRequest r){return service.reserve(r);}
 @PostMapping("/release") public Inventory release(@Valid @RequestBody StockOperationRequest r){return service.release(r);}
 @PostMapping("/dispatch") public Inventory dispatch(@Valid @RequestBody StockOperationRequest r){return service.dispatch(r);}
 @PostMapping("/transfer") public Inventory transfer(@Valid @RequestBody StockOperationRequest r){return service.transfer(r);}
 @GetMapping("/movements") public List<StockMovement> movements(){return service.movements();}
 @PostMapping("/temperature") public TemperatureReading temperature(@Valid @RequestBody TemperatureRequest r){return service.recordTemperature(r);}
 @GetMapping("/temperatures") public List<TemperatureReading> temperatures(){return service.temperatures();}
 @GetMapping("/temperature-alerts") public List<TemperatureReading> alerts(){return service.temperatureAlerts();}
}
