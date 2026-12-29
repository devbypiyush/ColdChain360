
package com.coldchain360.service;

import com.coldchain360.entity.Batch;
import com.coldchain360.repository.BatchRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BatchService {

    private final BatchRepository batchRepository;

    public BatchService(BatchRepository batchRepository) {
        this.batchRepository = batchRepository;
    }

    // Get all batches
    public List<Batch> getAllBatches() {
        return batchRepository.findAll();
    }

    // Get batch by ID
    public Optional<Batch> getBatchById(Long id) {
        return batchRepository.findById(id);
    }

    // Get batch by batch number
    public Optional<Batch> getBatchByNumber(String batchNumber) {
        return batchRepository.findByBatchNumber(batchNumber);
    }

    // Get batches by status
    public List<Batch> getBatchesByStatus(String status) {
        return batchRepository.findByStatus(status);
    }

    // Save batch
    public Batch saveBatch(Batch batch) {
        return batchRepository.save(batch);
    }

    // Delete batch
    public void deleteBatch(Long id) {
        batchRepository.deleteById(id);
    }
}
