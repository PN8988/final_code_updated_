package com.investment.trinity.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import com.dto.KycFormRequestDTO;
import com.dto.KycFormResponseDTO;
import com.investment.trinity.service.KycFormService;
import com.response.ApiResponse;

@RestController
@RequestMapping("/api/kyc")
public class KycFormController {

    private final KycFormService kycService;

    public KycFormController(KycFormService kycService) {
        this.kycService = kycService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<KycFormResponseDTO>> createKyc(@Valid @RequestBody KycFormRequestDTO dto) {
        return ResponseEntity.ok(new ApiResponse<>(true, "KYC created successfully", kycService.createKyc(dto)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<KycFormResponseDTO>> getByUserId(
            @PathVariable Long userId) {
        return ResponseEntity.ok(
            new ApiResponse<>(true, "Fetched",
                kycService.getKycByUserId(userId))
        );
    }
    
    @GetMapping("/status/{userId}")
    public ResponseEntity<ApiResponse<String>> getStatus(@PathVariable Long userId) {
        return ResponseEntity.ok(
            new ApiResponse<>(true, "KYC status fetched", kycService.getKycStatus(userId))
        );
    }
    
   
    @GetMapping
    public ResponseEntity<ApiResponse<List<KycFormResponseDTO>>> getAllKyc() {
        return ResponseEntity.ok(new ApiResponse<>(true, "All KYC fetched successfully", kycService.getAllKyc()));
    }

    @PutMapping("/updatekyc/{id}")
    public ResponseEntity<ApiResponse<KycFormResponseDTO>> updateKyc(@PathVariable Long id, 
            @Valid @RequestBody KycFormRequestDTO dto) {
        return ResponseEntity.ok(new ApiResponse<>(true, "KYC updated successfully", kycService.updateKyc(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteKyc(@PathVariable Long id) {
        kycService.deleteKyc(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "KYC deleted successfully", null));
    }
}
