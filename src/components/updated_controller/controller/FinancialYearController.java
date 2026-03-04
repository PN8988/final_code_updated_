package com.investment.trinity.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dto.FinancialYearRequestDTO;
import com.dto.FinancialYearResponseDTO;
import com.investment.trinity.service.FinancialYearService;

@RestController
@RequestMapping("/api/financial-years")
@CrossOrigin(origins="http://localhost:3000")
public class FinancialYearController {

    private final FinancialYearService service;

    public FinancialYearController(FinancialYearService service) {
        this.service = service;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<FinancialYearResponseDTO> create(
            @Valid @RequestBody FinancialYearRequestDTO dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<FinancialYearResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }
    
    
 // GET CURRENT ACTIVE FINANCIAL YEAR
    @GetMapping("/current")
    public ResponseEntity<FinancialYearResponseDTO> getCurrentFinancialYear() {

        var entity = service.getCurrentYear();

        FinancialYearResponseDTO dto = new FinancialYearResponseDTO();
        dto.setFinanceId(entity.getFinanceId());
        dto.setYearLabel(entity.getYearLabel());
        dto.setActive(entity.isActive());

        return ResponseEntity.ok(dto);
    }


    // GET ALL
    @GetMapping
    public ResponseEntity<List<FinancialYearResponseDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<FinancialYearResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody FinancialYearRequestDTO dto) {

        return ResponseEntity.ok(service.update(id, dto));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok("Financial Year deleted successfully");
    }
}
