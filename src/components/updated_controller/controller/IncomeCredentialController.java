package com.investment.trinity.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dto.IncomeCredentialResponseDTO;
import com.dto.IncomeCredentialsRequestDTO;
import com.investment.trinity.service.IncomeCredentialService;
import com.response.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/income-credentials")
public class IncomeCredentialController {

    private final IncomeCredentialService service;

    public IncomeCredentialController(IncomeCredentialService service) {
        this.service = service;
    }

    // ================= CREATE =================
    @PostMapping
    public ResponseEntity<ApiResponse<IncomeCredentialResponseDTO>> create(
            @Valid @RequestBody IncomeCredentialsRequestDTO dto) {

        IncomeCredentialResponseDTO response = service.create(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true,
                        "Income credentials created successfully",
                        response));
    }

    // ================= GET BY PAN =================
    @GetMapping("/pan/{panNumber}")
    public ResponseEntity<ApiResponse<IncomeCredentialResponseDTO>> getByPan(
            @PathVariable String panNumber) {

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Income credentials fetched successfully",
                        service.getByPan(panNumber)));
    }

    // ================= UPDATE =================
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<IncomeCredentialResponseDTO>> update(
            @PathVariable Long id,
            @Valid @RequestBody IncomeCredentialsRequestDTO dto) {

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Income credentials updated successfully",
                        service.update(id, dto)));
    }

    // ================= DELETE BY PAN =================
    @DeleteMapping("/pan/{panNumber}")
    public ResponseEntity<ApiResponse<Void>> deleteByPan(
            @PathVariable String panNumber) {

        service.deleteByPan(panNumber);

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Income credentials deleted successfully by PAN",
                        null));
    }
}