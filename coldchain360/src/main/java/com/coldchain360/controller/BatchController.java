
package com.coldchain360.controller;

import com.coldchain360.entity.Batch;
import com.coldchain360.service.BatchService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/batches")
@CrossOrigin(origins = "${app.cors.allowed-origins:http://localhost:5173}")
public class BatchController {

    private final BatchService batchService;

    public BatchController(BatchService batchService) {
        this.batchService = batchService;
    }

    // GET: Get all batches
    @GetMapping
    public List<Batch> getAllBatches() {
        return batchService.getAllBatches();
    }

    // GET: Get batch by ID
    @GetMapping("/{id}")
    public ResponseEntity<Batch> getBatchById(@PathVariable Long id) {
        return batchService.getBatchById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET: Get batch by batch number
    @GetMapping("/number/{batchNumber}")
    public ResponseEntity<Batch> getBatchByNumber(@PathVariable String batchNumber) {
        return batchService.getBatchByNumber(batchNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET: Get batches by status
    @GetMapping("/status/{status}")
    public List<Batch> getBatchesByStatus(@PathVariable String status) {
        return batchService.getBatchesByStatus(status);
    }

    // POST: Add batch
    @PostMapping
    public ResponseEntity<Batch> saveBatch(@RequestBody Batch batch) {
        Batch savedBatch = batchService.saveBatch(batch);
        return ResponseEntity.ok(savedBatch);
    }

    // DELETE: Delete batch
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBatch(@PathVariable Long id) {
        batchService.deleteBatch(id);
        return ResponseEntity.noContent().build();
    }
}
