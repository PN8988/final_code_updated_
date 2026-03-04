package com.investment.trinity.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dto.FinancialRecordDTO;
import com.dto.FinancialRecordResponseDTO;
import com.investment.trinity.service.FinancialRecordService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/financial-records")
@CrossOrigin(origins = "http://localhost:3000")
public class FinancialRecordController {

    private final FinancialRecordService financialRecordService;

    public FinancialRecordController(FinancialRecordService financialRecordService) {
        this.financialRecordService = financialRecordService;
    }

    // ================= CREATE =================
    @PostMapping
    public ResponseEntity<FinancialRecordResponseDTO> createRecord(
            @Valid @RequestBody FinancialRecordDTO requestDTO) {

        return ResponseEntity.ok(financialRecordService.save(requestDTO));
    }

    // ================= UPDATE =================
    @PutMapping("/{id}")
    public ResponseEntity<FinancialRecordResponseDTO> updateRecord(
            @PathVariable Long id,
            @RequestBody FinancialRecordDTO requestDTO) {

        return ResponseEntity.ok(financialRecordService.update(id, requestDTO));
    }

    // ================= GET BY ID =================
    @GetMapping("/{id}")
    public ResponseEntity<FinancialRecordResponseDTO> getRecordById(
            @PathVariable Long id) {

        return ResponseEntity.ok(financialRecordService.getById(id));
    }

    // ================= GET BY CLIENT =================
    @GetMapping("/client/{clientProfileId}")
    public ResponseEntity<List<FinancialRecordResponseDTO>> getByClient(
            @PathVariable Long clientProfileId) {

        return ResponseEntity.ok(financialRecordService.getByClient(clientProfileId));
    }

    // ================= DELETE =================
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRecord(@PathVariable Long id) {

        financialRecordService.delete(id);
        return ResponseEntity.ok("Financial record deleted successfully");
    }
}
